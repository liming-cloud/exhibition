// 后台原型逐页截图（1440 宽）：先走登录页登录，再依次打开各页面和常用弹窗
// 用法：NODE_PATH=<playwright 所在 node_modules> node admin-screenshots.cjs <后台地址> <输出目录>
// 输出 <输出目录>/后台-xx-名称.png，并在标准输出逐行打印「文件名|路由」供画廊使用
const { chromium } = require('playwright')
const [base, out] = process.argv.slice(2)

const pages = [
  ['02-概览', '/dashboard'],
  ['03-展会列表', '/exhibition/list'],
  ['04-编辑展会', '/exhibition/edit/1'],
  ['05-报名管理', '/exhibition/registration'],
  ['06-市场资讯', '/content/news'],
  ['07-编辑资讯', '/content/news/edit/2'],
  ['08-补贴政策', '/content/policy'],
  ['09-编辑补贴', '/content/policy/edit/1'],
  ['10-案例', '/content/cases'],
  ['11-首页轮播图', '/content/carousel'],
  ['12-联系信息', '/site/contact'],
  ['13-顾问', '/site/consultant'],
  ['14-资料下载', '/content/download']
]

;(async () => {
  const browser = await chromium.launch()
  const page = await browser.newPage({ viewport: { width: 1440, height: 900 } })
  const shot = async (name, path) => {
    await page.screenshot({ path: `${out}/后台-${name}.png`, fullPage: true })
    console.log(`后台-${name}.png|${path}`)
  }
  const open = async (path) => {
    await page.evaluate((h) => (window.location.hash = h), path)
    await page.waitForLoadState('networkidle')
    await page.waitForTimeout(2500)
  }

  await page.goto(`${base}#/login`)
  await page.waitForSelector('input[autocomplete="current-password"]')
  await page.waitForTimeout(800)
  await shot('01-登录', '/login')
  await page.fill('input[autocomplete="current-password"]', 'demo')
  await page.click('button:has-text("登录")')
  await page.waitForURL(/#\/dashboard/)

  for (const [name, path] of pages) {
    await open(path)
    await shot(name, path)
  }

  // 常用交互：报名详情抽屉、轮播图弹窗、删除确认、修改密码
  await open('/exhibition/registration')
  await page.locator('.art-table tbody tr').first().locator('.row-title').click()
  await page.waitForTimeout(800)
  await shot('14-报名详情', '/exhibition/registration')
  await page.keyboard.press('Escape')

  await open('/content/carousel')
  await page.locator('.art-table tbody tr').first().locator('.art-button-table, [class*=text-secondary]').first().click()
  await page.waitForTimeout(800)
  await shot('15-编辑轮播图', '/content/carousel')
  await page.keyboard.press('Escape')

  await open('/exhibition/list')
  await page.locator('.art-table tbody tr').first().locator('[class*=text-error]').click()
  await page.waitForTimeout(800)
  await shot('16-删除确认', '/exhibition/list')
  await page.click('.el-message-box button:has-text("取消")')

  await page.hover('.el-avatar')
  await page.waitForTimeout(500)
  await page.click('.btn-item:has-text("修改密码")')
  await page.waitForTimeout(800)
  await shot('17-修改密码', '/dashboard')

  await browser.close()
})().catch((e) => {
  console.error(e)
  process.exit(1)
})
