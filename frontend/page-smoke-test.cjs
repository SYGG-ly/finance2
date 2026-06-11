const { chromium } = require('playwright')
const fs = require('fs')
const path = require('path')

const baseUrl = 'http://127.0.0.1:5173'
const outDir = path.join('F:\\实习项目\\frontend', 'playwright-artifacts')

async function ensureDir(dir) {
  await fs.promises.mkdir(dir, { recursive: true })
}

async function saveShot(page, name) {
  await page.screenshot({ path: path.join(outDir, `${name}.png`), fullPage: true })
}

async function login(page, username, password) {
  await page.goto(`${baseUrl}/login`, { waitUntil: 'domcontentloaded' })
  await page.waitForTimeout(5000)
  await page.locator('.el-input__inner').nth(0).fill(username)
  await page.locator('.el-input__inner').nth(1).fill(password)
  await page.getByRole('button').last().click()
  await page.waitForURL(/dashboard|\/$/)
}

async function run() {
  await ensureDir(outDir)
  const browser = await chromium.launch({
    headless: true,
    executablePath: 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  })
  const context = await browser.newContext({ viewport: { width: 1440, height: 960 } })
  const page = await context.newPage()

  const results = []

  try {
    await login(page, 'admin', '123456')
    await page.waitForLoadState('networkidle')
    results.push({ page: 'login', passed: /dashboard/.test(page.url()), detail: page.url() })
    await saveShot(page, '01-dashboard')

    results.push({
      page: 'dashboard',
      passed: await page.locator('.chart-box').count() >= 3,
      detail: `charts=${await page.locator('.chart-box').count()}`,
    })

    await page.goto(`${baseUrl}/users`)
    await page.waitForLoadState('networkidle')
    results.push({
      page: 'users-list',
      passed: await page.locator('text=新增用户').count() > 0,
      detail: 'loaded users page',
    })
    await saveShot(page, '02-users')

    await page.goto(`${baseUrl}/categories`)
    await page.waitForLoadState('networkidle')
    results.push({
      page: 'categories-list',
      passed: await page.locator('text=新增分类').count() > 0,
      detail: 'loaded categories page',
    })
    await saveShot(page, '03-categories')

    await page.goto(`${baseUrl}/records`)
    await page.waitForLoadState('networkidle')
    results.push({
      page: 'records-list',
      passed: await page.locator('text=批量删除').count() > 0 && await page.locator('text=今日').count() > 0,
      detail: 'filters and batch actions visible',
    })
    await page.getByRole('button', { name: '今日' }).click()
    await page.waitForTimeout(800)
    const detailButton = page.getByRole('button', { name: '详情' }).first()
    if (await detailButton.count()) {
      await detailButton.click()
      await page.waitForTimeout(500)
    }
    const detailVisible = await page.locator('.el-dialog').filter({ hasText: '记录详情' }).count()
    results.push({
      page: 'records-detail',
      passed: detailVisible > 0,
      detail: `detailDialogs=${detailVisible}`,
    })
    await saveShot(page, '04-records')
    await page.keyboard.press('Escape')

    await page.goto(`${baseUrl}/logs`)
    await page.waitForLoadState('networkidle')
    results.push({
      page: 'logs-list',
      passed: await page.locator('text=重置').count() > 0,
      detail: 'loaded logs page',
    })
    await saveShot(page, '05-logs')

    const financePage = await context.newPage()
    await login(financePage, 'finance', '123456')
    await financePage.waitForLoadState('networkidle')
    await saveShot(financePage, '06-finance-dashboard')
    const hasLogsMenu = await financePage.locator('.el-menu-item').filter({ hasText: '操作日志' }).count()
    results.push({
      page: 'finance-permission-menu',
      passed: hasLogsMenu === 0,
      detail: `logsMenuCount=${hasLogsMenu}`,
    })
    await financePage.goto(`${baseUrl}/logs`)
    await financePage.waitForTimeout(1200)
    results.push({
      page: 'finance-permission-route',
      passed: !/\/logs$/.test(financePage.url()),
      detail: financePage.url(),
    })
    await saveShot(financePage, '07-finance-route-guard')
    await financePage.close()
  } finally {
    await browser.close()
  }

  await fs.promises.writeFile(
    path.join(outDir, 'report.json'),
    JSON.stringify(results, null, 2),
    'utf8',
  )
  console.log(JSON.stringify(results, null, 2))
}

run().catch((error) => {
  console.error(error)
  process.exit(1)
})
