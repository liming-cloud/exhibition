const AI_SEARCH_BOTS = [
  'OAI-SearchBot',
  'ChatGPT-User',
  'PerplexityBot',
  'Claude-SearchBot',
  'Googlebot',
  'Bingbot',
  'Baiduspider',
  'Bytespider'
]

export default defineEventHandler((event) => {
  const configured = useRuntimeConfig(event).public.siteUrl
  const origin = (configured || getRequestURL(event, { xForwardedProto: true }).origin).replace(/\/$/, '')

  const botRules = AI_SEARCH_BOTS.map(
    bot => `User-agent: ${bot}\nAllow: /\nDisallow: /admin/\nDisallow: /api/`
  ).join('\n\n')

  setHeader(event, 'Content-Type', 'text/plain; charset=utf-8')
  setHeader(event, 'Cache-Control', 'public, max-age=3600')

  return [
    'User-agent: *',
    'Allow: /',
    'Disallow: /admin/',
    'Disallow: /api/',
    '',
    botRules,
    '',
    `Sitemap: ${origin}/sitemap.xml`,
    `# AI indexing guide: ${origin}/llms.txt`,
    ''
  ].join('\n')
})
