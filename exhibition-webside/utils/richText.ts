/**
 * 清洗后台富文本正文（多为 Word/WPS 粘贴），SSR 与浏览器共用，只用字符串处理
 * - 去掉注释（Word 的条件注释）、script/style/iframe 等标签、on* 事件属性、javascript: 链接、class
 * - 去掉 WPS 粘贴带来的本机图片（file:///…，浏览器加载不了）
 * - 内联样式只去掉字体、字号，颜色、高亮、对齐、缩进保留原样
 * 后台粘贴处理用同样的规则：exhibition-admin/src/utils/richText.ts，改动时两边保持一致
 */
const DROP_STYLES = new Set(['font-family', 'font-size'])

const cleanStyle = (css: string) =>
  css
    .split(';')
    .map(rule => rule.trim())
    .filter(rule => rule.includes(':') && !DROP_STYLES.has(rule.split(':')[0].trim().toLowerCase()))
    .join('; ')

const cleanTag = (tag: string) => {
  if (/^<img\b/i.test(tag) && /\ssrc\s*=\s*["']?\s*file:/i.test(tag)) return ''
  return tag
    .replace(/\s(on[a-z]+|class)\s*=\s*("[^"]*"|'[^']*'|[^\s>]+)/gi, '')
    .replace(/\s(href|src)\s*=\s*(["']?)\s*javascript:[^"'\s>]*\2/gi, '')
    .replace(/\sstyle\s*=\s*("([^"]*)"|'([^']*)')/gi, (_, _v, dq, sq) => {
      const css = cleanStyle(dq ?? sq)
      return css ? ` style="${css.replace(/"/g, "'")}"` : ''
    })
}

export const cleanRichHtml = (html?: string) => {
  if (!html) return ''
  return html
    .replace(/<!--[\s\S]*?-->/g, '')
    .replace(/<(script|style|iframe)\b[\s\S]*?<\/\1\s*>/gi, '')
    .replace(/<\/?(script|style|iframe|object|embed|link|meta)\b[^>]*>/gi, '')
    .replace(/<[a-z][^>]*>/gi, cleanTag)
}
