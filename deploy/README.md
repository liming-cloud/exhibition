# 部署说明

只有一套部署方式：**Release 包 + Docker Compose**，本机和服务器完全一致。

- Release 包（`exhibition-<版本>.tar.gz`）只包含构建产物和运行配置：`app/admin.jar`、`app/webside`（Nuxt 产物）、`app/admin-dist`（后台静态文件）、compose、nginx 配置、运维脚本。
- 运行时只使用官方基础镜像：`mysql:8.0.40`、`eclipse-temurin:17-jre`、`node:22-alpine`、`nginx:1.27-alpine`。服务器上不拉代码、不构建。

| 服务 | 说明 |
|---|---|
| `nginx` | 唯一对外入口：`/` 官网，`/admin/` 后台，`/api/` 后端（去掉前缀转发）；服务器上额外监听 443 |
| `webside` | 官网 Nuxt SSR，`NUXT_API_BASE` 指向后端 |
| `admin-api` | Spring Boot 后端；上传文件存在 `upload-data` 卷（容器内路径沿用旧服务器路径，数据库里存的是这个绝对路径） |
| `mysql` | MySQL 8.0.40，`mysql-data` 卷，不对外暴露端口 |

## 安装目录

```
$EXH_HOME/                 服务器 /opt/exhibition，本机建议 ~/exhibition-local
├── .env                   密码、端口与后台账号（首次安装自动生成，权限 600）
├── certs/                 HTTPS 证书（仅服务器，由 acme.sh 安装和续期）
├── releases/exhibition-*  最近 3 个版本
└── current -> releases/…  当前版本
```

## 打包与发布（本机）

需要 Node 22 + pnpm 9、JDK 17、Maven。

```bash
deploy/scripts/release.sh v1.0.0                 # 生成 deploy/out/exhibition-v1.0.0.tar.gz
gh release create v1.0.0 deploy/out/exhibition-v1.0.0.tar.gz --title v1.0.0
```

## 安装 / 升级 / 回滚

```bash
export EXH_HOME=~/exhibition-local               # 服务器省略，默认 /opt/exhibition
# 本机首次安装前可先写 $EXH_HOME/.env，设置 HTTP_PORT=8088 避免占用 80
scripts/install.sh <Release 包路径或下载地址>     # 安装或升级，完成后会等待健康检查通过
scripts/install.sh <旧版本包>                     # 回滚 = 安装旧版本
scripts/restore.sh exhibition.sql uploads.tgz    # 导入数据库导出文件与上传文件（覆盖同名表）
```

## 后台账号

后台只有一个管理员账号，配置在 `$EXH_HOME/.env`，缺少任何一项时 install.sh 会停下并提示：

| 配置 | 说明 |
|---|---|
| `ADMIN_USERNAME` | 用户名，默认 `admin` |
| `ADMIN_PASSWORD_HASH` | **初始密码**的 BCrypt 哈希；哈希里有 `$`，**必须用单引号**：`ADMIN_PASSWORD_HASH='$2y$10$...'` |
| `AUTH_SECRET` | 登录令牌的签名密钥，至少 32 个字符；首次安装自动生成，手动生成用 `openssl rand -hex 32` |

生成密码哈希（交互输入密码，不留在命令历史；macOS 自带 `htpasswd`，服务器用 docker 运行）：

```bash
htpasswd -nBC 10 admin | cut -d: -f2                                        # 本机
docker run --rm -it httpd:2.4-alpine htpasswd -nBC 10 admin | cut -d: -f2   # 服务器
```

密码存在数据库 `admin_account` 表（迁移 003）。后端启动时，表里没有 `ADMIN_USERNAME` 对应的记录，就用 `.env` 的 `ADMIN_PASSWORD_HASH` 写入一条，之后以表里的密码为准：

- 改密码：后台右上角用户菜单 →「修改密码」。改完所有设备（包括当前这台）都要用新密码重新登录。已有记录后再改 `.env` 的 `ADMIN_PASSWORD_HASH` 不会生效。
- 忘记密码：删除账号记录并重启后端，密码恢复为 `.env` 的初始密码（`.env` 里的哈希对应的密码也忘了，就先按上面的方法生成新哈希写进 `.env`）：

  ```bash
  source scripts/common.sh
  dc exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" exhibition -e "DELETE FROM admin_account"'
  dc up -d --force-recreate admin-api
  ```

  重置后令牌版本号从 0 重新开始，怀疑有人拿到过旧令牌时，同时更换 `AUTH_SECRET`。
- 改用户名：改 `.env` 的 `ADMIN_USERNAME` 后执行 `dc up -d admin-api` 重启后端，新用户名使用 `.env` 的初始密码。
- 登录令牌 12 小时有效；改密码、更换 `AUTH_SECRET` 或用户名会让所有已登录的人重新登录。
- 同一 IP 连续登录失败 5 次锁定 15 分钟（后台改密码时输错旧密码也计入）；重启后端可立即解锁。

日常命令（`source scripts/common.sh` 后可用 `dc`，等同于对当前版本执行 docker compose）：

```bash
dc ps
dc logs -f admin-api
dc exec mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --databases exhibition' > backup.sql
```

## 上传文件同步与核对

上传文件在 `admin-api` 容器的 `$UPLOAD` 目录（`upload-data` 卷），路径沿用旧服务器的 `/Users/sunliming/work/text`。下面的步骤都可以重复执行，同名文件直接覆盖。

```bash
# 1. 导出（只读）。旧部署在主机目录，切换后在容器里
ssh root@<服务器> 'tar -czf - -C /Users/sunliming/work/text .' > deploy/local-data/uploads.tgz
ssh root@<服务器> 'cd /opt/exhibition && source current/scripts/common.sh && dc exec -T admin-api sh -c "tar -czf - -C \$UPLOAD ."' > deploy/local-data/uploads.tgz

# 2. 导入到目标环境（本机 EXH_HOME=~/exhibition-local），只换文件不动数据库
source scripts/common.sh
dc exec -T admin-api sh -c 'tar -xzf - -C "$UPLOAD"' < deploy/local-data/uploads.tgz

# 3. 核对：数据库里引用的文件能否通过 /api/file/preview 打开
scripts/check-uploads.sh
```

`check-uploads.sh` 输出「引用数 / 可打开数 / 缺失清单」，有打不开的上传文件时退出码为 1。富文本里 `file:///` 开头的图片是编辑时从 Word/WPS 粘贴进来的本机临时文件，任何环境都打不开，脚本单独列出，需要在后台重新上传。

## 线上服务器（topexpo.com.cn）

阿里云 ECS（Alibaba Cloud Linux 3，2 核 1.8G + 2G swap，40G 系统盘），2026-12-01 从旧部署切换而来（#24）。以下为当天实测布局。

| 路径 | 内容 |
|---|---|
| `/opt/exhibition/.env` | 7 项配置：`DB_PASSWORD`、`HTTP_PORT=80`、`COMPOSE_FILE`（http + https 两个 compose 文件）、`CERT_DIR`、后台账号三项；权限 600 |
| `/opt/exhibition/current` | 指向 `releases/exhibition-<版本>`（切换时为 `exhibition-0fb2470`） |
| `/opt/exhibition/certs/` | `fullchain.pem`、`privkey.pem`，由 acme.sh 写入 |
| `/var/lib/docker/volumes/exhibition_mysql-data/_data` | 数据库（容器内 `/var/lib/mysql`） |
| `/var/lib/docker/volumes/exhibition_upload-data/_data` | 上传文件（容器内 `/Users/sunliming/work/text`，数据库里存的是容器内路径） |
| `/root/legacy-backup-20261201-160144/` | 旧部署备份（数据库、上传文件、旧配置、MySQL 数据目录），确认无用后可删 |

| 容器 | 对外端口 | 挂载（除数据卷外都是只读） |
|---|---|---|
| `exhibition-nginx-1` | 80、443（80 跳 443） | `current/app/admin-dist`、`certs/`、`current/nginx/https.conf`、`current/nginx/locations.conf` |
| `exhibition-webside-1` | 无 | `current/app/webside` |
| `exhibition-admin-api-1` | 无 | `current/app/admin.jar`、上传数据卷 |
| `exhibition-mysql-1` | 无 | 数据库数据卷 |

系统层：
- Docker 开机自启，容器 `restart: unless-stopped`，服务器重启后自动恢复。`/etc/docker/daemon.json` 配置镜像站 `docker.m.daocloud.io`，日志每个文件 20m、保留 3 个
- swap：`/swapfile` 2G，已写入 `/etc/fstab`
- 证书：`/root/.acme.sh/` 的 `*.topexpo.com.cn` 泛域名证书，阿里云 DNS 验证；root 的 cron 每天 00:26 检查续期，续期后写入 `/opt/exhibition/certs` 并执行 `docker exec exhibition-nginx-1 nginx -s reload`

日常运维（root，`cd /opt/exhibition && source current/scripts/common.sh` 后使用 `dc`，更多命令见上文「日常命令」）：

```bash
# 备份：数据库 + 上传文件
dc exec -T mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --databases exhibition' > /root/backup-$(date +%F).sql
dc exec -T admin-api sh -c 'tar -czf - -C "$UPLOAD" .' > /root/uploads-$(date +%F).tgz

# 升级：本机 deploy/scripts/release.sh 打包，scp 到服务器后安装
bash current/scripts/install.sh /root/exhibition-<版本>.tar.gz
# 新版本带迁移时：先按上面备份，再按 sql/README.md 执行 current/sql/migrations/ 里未执行过的迁移，然后 dc restart admin-api
bash current/scripts/check-uploads.sh    # 核对图片

# 回滚：安装旧版本包；或直接切回旧版本目录（迁移需要另外回滚）
ln -sfn releases/exhibition-<旧版本> current && dc up -d --force-recreate
```

## 服务器首次切换（替换旧部署，2026-12-01 已完成）

旧部署是主机上的 nginx + systemd 后端 + pm2 官网 + MySQL。按下面顺序切换，停机时间大约是第 3～5 步（几分钟）。

1. **初始化**（不影响线上）：安装 Docker、配置镜像加速、添加 2G swap、把证书安装到 `/opt/exhibition/certs`，并生成启用 HTTPS 的 `.env`。
   ```bash
   DOMAIN=topexpo.com.cn scripts/server-init.sh
   ```
2. **预检**（只读）：`scripts/cleanup-legacy.sh plan`，核对要停用、删除和卸载的内容。
3. **停旧**：`scripts/cleanup-legacy.sh stop`。先备份到 `/root/legacy-backup-<时间>/`（数据库导出、上传文件、/bash、nginx 配置、MySQL 数据目录），再停用旧服务。
4. **装新**：`scripts/install.sh https://github.com/liming-cloud/exhibition/releases/download/<版本>/exhibition-<版本>.tar.gz`（也可以本机 `release.sh` 打包后 scp 到服务器，传本地包路径）
5. **导数据**：`scripts/restore.sh /root/legacy-backup-<时间>/exhibition.sql /root/legacy-backup-<时间>/uploads.tgz`
   - 旧库结构比新版本旧，导入后按 `sql/README.md` 依次执行迁移（Release 包里带 `sql/`；迁移 003 执行前后台登录会报错）：
     ```bash
     cd /opt/exhibition && source current/scripts/common.sh
     for f in current/sql/migrations/00[1-5]-*[!k].sql; do   # 跳过 *.rollback.sql
       dc exec -T mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" exhibition' < "$f" || break
     done
     dc restart admin-api
     ```
6. **验证**：`scripts/check-uploads.sh` 核对图片全部能打开（缺失数应为 0）；访问 https://topexpo.com.cn/ 和 /admin/，检查展会、案例、图片。
   - 有问题就回滚：先 `dc down`，再执行 `scripts/cleanup-legacy.sh rollback`。
7. **清理**（不可逆）：`scripts/cleanup-legacy.sh purge`。会检查新环境已在运行且有数据，然后要求输入 `PURGE` 确认，删除旧文件并卸载 nginx、mysql-community、java-17、nodejs、pm2/pnpm。保留 acme.sh 证书续期和备份目录。

`deploy/local-data/`（线上数据导出）、`deploy/out/`（构建产物）和 `.env` 都已加入 .gitignore，不要提交。
