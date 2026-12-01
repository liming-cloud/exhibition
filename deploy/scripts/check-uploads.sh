#!/usr/bin/env bash
# 核对数据库里引用的上传文件能否通过后端预览接口打开（只读，可重复执行）
# 用法：check-uploads.sh
# 输出：引用数 / 可打开数 / 缺失清单；有打不开的上传文件时退出码为 1。
# 「file:///」开头的是编辑时从 Word/WPS 粘贴进富文本的本机临时文件，任何环境都打不开，单独列出、不计入退出码。
source "$(dirname "$0")/common.sh"

# 从数据库导出中提取引用，每行输出：表名<TAB>类型(upload|local)<TAB>路径
# 识别三种写法：富文本里的 /api/file/preview?path=<编码路径>、字段里的绝对路径、新版上传返回的相对路径（年/月/随机名）
EXTRACT='
import re, sys
from urllib.parse import unquote
ext = r"\.(?:png|jpe?g|gif|webp|bmp|svg|ico|pdf|docx?|xlsx?|pptx?|zip|mp4)"
pats = [
    ("upload", re.compile(r"preview\?path=([^\"\x27\\\s&<>]+)"), unquote),
    ("local", re.compile(r"(file:///[^\"\x27\\\s)<>]+)"), lambda s: s),
    ("upload", re.compile(r"(?<=[\"\x27])(/[^\"\x27\\<>?]+" + ext + r")(?=[\\\"\x27])", re.I), lambda s: s),
    ("upload", re.compile(r"(?<![\w/%.=])(\d{4}/\d{2}/[0-9a-f]{32}(?:\.[a-z0-9]+)?)(?![\w.])"), lambda s: s),
]
seen = set()
for line in sys.stdin:
    m = re.match(r"INSERT INTO `(\w+)`", line)
    if not m:
        continue
    for kind, pat, conv in pats:
        for raw in pat.findall(line):
            key = (m.group(1), kind, conv(raw))
            if key not in seen:
                seen.add(key)
                print("\t".join(key))
'

log "导出数据库并提取文件引用"
refs=$(dc exec -T mysql sh -c 'exec mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --no-create-info --skip-extended-insert exhibition 2>/dev/null' \
  | python3 -c "$EXTRACT")

# 在 nginx 容器里直接请求后端（绕开 80 端口的 HTTPS 跳转），每行输出：状态码<TAB>路径
log "逐个请求 /api/file/preview"
checked=$(printf '%s\n' "$refs" | awk -F'\t' '$2=="upload"{print $3}' | sort -u \
  | dc exec -T nginx sh -c 'while IFS= read -r p; do
      code=$(curl -s -o /dev/null -w "%{http_code}" -G --data-urlencode "path=$p" http://admin-api:8080/file/preview)
      printf "%s\t%s\n" "$code" "$p"
    done')

total=$(printf '%s\n' "$checked" | grep -c . || true)
ok=$(printf '%s\n' "$checked" | grep -c '^200	' || true)
missing=$(printf '%s\n' "$checked" | grep -v '^200	' | grep . || true)
local_refs=$(printf '%s\n' "$refs" | awk -F'\t' '$2=="local"' || true)

echo "上传文件引用：${total} 个（去重），可打开：${ok} 个，缺失：$((total - ok)) 个"
if [ -n "$missing" ]; then
  echo "缺失清单（状态码 / 路径 / 引用它的表）："
  printf '%s\n' "$missing" | while IFS=$'\t' read -r code p; do
    tables=$(printf '%s\n' "$refs" | awk -F'\t' -v p="$p" '$3==p{print $1}' | sort -u | paste -sd, -)
    printf '  %s  %s  [%s]\n' "$code" "$p" "$tables"
  done
fi
if [ -n "$local_refs" ]; then
  echo "富文本里的本机路径（file:///，需在后台重新上传图片）：$(printf '%s\n' "$local_refs" | grep -c .) 个"
  printf '%s\n' "$local_refs" | awk -F'\t' '{print $1}' | sort | uniq -c | awk '{printf "  %s：%s 个\n", $2, $1}'
fi
[ -z "$missing" ]
