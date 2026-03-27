#!/usr/bin/env node

/**
 * 鐗堟湰鏇存柊鑴氭湰
 * 鐢ㄤ簬鏇存柊 version.json 閰嶇疆鏂囦欢
 * 
 * 浣跨敤鏂规硶锛? * node scripts/update-version.js --version=1.2.1 --type=patch --title="闂淇"
 */

const fs = require('fs')
const path = require('path')
const { program } = require('commander')

// 瑙ｆ瀽鍛戒护琛屽弬鏁?program
  .option('-v, --version <version>', '鐗堟湰鍙?)
  .option('-t, --type <type>', '鐗堟湰绫诲瀷 (major|minor|patch|hotfix)')
  .option('--title <title>', '鐗堟湰鏍囬')
  .option('--description <description>', '鐗堟湰鎻忚堪')
  .option('--features <features>', '鏂板姛鑳藉垪琛紝鐢ㄩ€楀彿鍒嗛殧')
  .option('--changelog <changelog>', '鏇存柊鏃ュ織閾炬帴')
  .option('--new', '鏍囪涓烘柊鐗堟湰')
  .parse()

const options = program.opts()

// 鐗堟湰閰嶇疆鏂囦欢璺緞
const versionConfigPath = path.join(__dirname, '../src/config/version.json')

// 璇诲彇褰撳墠閰嶇疆
let config
try {
  const configContent = fs.readFileSync(versionConfigPath, 'utf8')
  config = JSON.parse(configContent)
} catch (error) {
  console.error('璇诲彇鐗堟湰閰嶇疆鏂囦欢澶辫触:', error.message)
  process.exit(1)
}

// 楠岃瘉蹇呴渶鍙傛暟
if (!options.version) {
  console.error('閿欒: 蹇呴』鎸囧畾鐗堟湰鍙?)
  process.exit(1)
}

if (!options.type || !['major', 'minor', 'patch', 'hotfix'].includes(options.type)) {
  console.error('閿欒: 蹇呴』鎸囧畾鏈夋晥鐨勭増鏈被鍨?(major|minor|patch|hotfix)')
  process.exit(1)
}

// 鍒涘缓鏂扮増鏈璞?const newVersion = {
  version: options.version,
  type: options.type,
  date: new Date().toISOString().split('T')[0], // YYYY-MM-DD 鏍煎紡
  title: options.title || getDefaultTitle(options.type),
  description: options.description || getDefaultDescription(options.type),
  features: options.features ? options.features.split(',').map(f => f.trim()) : [],
  changelog: options.changelog || `https://gitee.com/LiexIoT/Universal-IoT-Java/releases/tag/v${options.version}`,
  isNew: options.new || false
}

// 鑾峰彇榛樿鏍囬
function getDefaultTitle(type) {
  const titles = {
    major: '閲嶅ぇ鍔熻兘鏇存柊',
    minor: '鍔熻兘鏇存柊',
    patch: '闂淇',
    hotfix: '绱ф€ヤ慨澶?
  }
  return titles[type]
}

// 鑾峰彇榛樿鎻忚堪
function getDefaultDescription(type) {
  const descriptions = {
    major: '閲嶅ぇ鐗堟湰鏇存柊锛屽寘鍚噸瑕佹柊鍔熻兘鍜屾敼杩?,
    minor: '鏂板鍔熻兘锛屼紭鍖栫敤鎴蜂綋楠?,
    patch: '淇宸茬煡闂锛屾彁鍗囩郴缁熺ǔ瀹氭€?,
    hotfix: '绱ф€ヤ慨澶嶅叧閿棶棰?
  }
  return descriptions[type]
}

// 灏嗘柊鐗堟湰娣诲姞鍒伴厤缃腑锛堟坊鍔犲埌寮€澶达級
config.versions.unshift(newVersion)

// 鏇存柊褰撳墠鐗堟湰
config.currentVersion = options.version

// 淇濆瓨閰嶇疆
try {
  fs.writeFileSync(versionConfigPath, JSON.stringify(config, null, 2))
  console.log('鉁?鐗堟湰閰嶇疆鏇存柊鎴愬姛!')
  console.log(`馃摝 鐗堟湰: ${newVersion.version}`)
  console.log(`馃彿锔? 绫诲瀷: ${newVersion.type}`)
  console.log(`馃搮 鏃ユ湡: ${newVersion.date}`)
  console.log(`馃摑 鏍囬: ${newVersion.title}`)
  console.log(`馃敆 鏇存柊鏃ュ織: ${newVersion.changelog}`)
} catch (error) {
  console.error('淇濆瓨鐗堟湰閰嶇疆鏂囦欢澶辫触:', error.message)
  process.exit(1)
}

// 鎻愮ず鏇存柊 CHANGELOG.md
console.log('\n馃挕 鎻愮ず: 璇疯寰楁洿鏂?CHANGELOG.md 鏂囦欢浠ヤ繚鎸佹枃妗ｅ悓姝?)

