<template>
  <div class="system-page page-wrap">
    <el-card shadow="never" class="banner-card">
      <div class="banner-content">
        <h1>{{ current.title }}</h1>
        <p>{{ current.subtitle }}</p>
      </div>
    </el-card>
    <el-card shadow="never" class="select-card">
      <div class="select-row">
        <div class="select-group">
          <label>系统</label>
          <el-radio-group v-model="selectedSystem" size="small" @change="onSystemChange">
            <el-radio-button v-for="s in systems" :key="s" :label="s">{{ s }}</el-radio-button>
          </el-radio-group>
        </div>
        <div class="select-group">
          <label>版本</label>
          <el-radio-group v-model="selectedChannel" size="small">
            <el-radio-button v-for="v in versionOptions" :key="v" :label="v">{{ v }}</el-radio-button>
          </el-radio-group>
        </div>
        <div class="select-group">
          <label>版本类型</label>
          <el-radio-group v-model="selectedEdition" size="small">
            <el-radio-button label="consumer">消费者版</el-radio-button>
            <el-radio-button label="commercial">商业版</el-radio-button>
          </el-radio-group>
        </div>
      </div>
    </el-card>
    <el-card shadow="never" class="info-card">
      <template #header><span>说明与下载</span></template>
      <div class="intro-block">
        <h3>{{ current.name }}</h3>
        <p class="intro-text">{{ current.intro }}</p>
        <ul class="tips">
          <li v-for="(t, i) in current.tips" :key="i">{{ t }}</li>
        </ul>
      </div>
      <el-descriptions v-if="current.filename" :column="2" border class="meta-desc">
        <el-descriptions-item label="典型镜像说明">{{ current.filename }}</el-descriptions-item>
        <el-descriptions-item label="获取方式">{{ current.howToGet }}</el-descriptions-item>
      </el-descriptions>
      <div class="download-area">
        <el-button type="primary" size="large" tag="a" :href="current.downloadUrl" target="_blank" rel="noopener noreferrer">
          打开官方下载页
        </el-button>
        <el-button size="large" @click="copyDownloadLink">复制下载页链接</el-button>
        <el-input :model-value="current.downloadUrl" readonly style="margin-top:12px" />
        <p v-if="current.extraUrl" class="extra-link">
          <span>备用：</span>
          <a :href="current.extraUrl" target="_blank" rel="noopener">{{ current.extraLabel }}</a>
        </p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

type Entry = {
  title: string
  subtitle: string
  name: string
  intro: string
  tips: string[]
  filename: string
  howToGet: string
  downloadUrl: string
  extraUrl?: string
  extraLabel?: string
}

const systems = ['Win11', 'Win10', 'Win8', 'Win7'] as const
type SystemKey = (typeof systems)[number]

const selectedSystem = ref<SystemKey>('Win11')
const selectedChannel = ref('23H2')
const selectedEdition = ref<'consumer' | 'commercial'>('consumer')

const win11Channels = ['23H2', '22H2', '21H2', 'Beta', 'Dev']
const win10Channels = ['22H2', '21H2', '20H2', 'LTSC']
const win8Channels = ['8.1 标准']
const win7Channels = ['SP1 说明']

const versionOptions = computed(() => {
  switch (selectedSystem.value) {
    case 'Win11': return win11Channels
    case 'Win10': return win10Channels
    case 'Win8': return win8Channels
    case 'Win7': return win7Channels
    default: return win11Channels
  }
})

function onSystemChange() {
  const opts = versionOptions.value
  if (!opts.includes(selectedChannel.value)) selectedChannel.value = opts[0]
}

watch(selectedSystem, onSystemChange)

/** 与 Win10/11 同级：software-download 子站；商业版勿用已下线的 VLSC 旧 URL（易 404） */
const MS_WIN11 = 'https://www.microsoft.com/zh-cn/software-download/windows11'
const MS_WIN10 = 'https://www.microsoft.com/zh-cn/software-download/windows10'
/** 8.1 ISO 页；若中文站异常可用英文站 */
const MS_WIN81 = 'https://www.microsoft.com/zh-cn/software-download/windows8ISO'
const MS_WIN81_EN = 'https://www.microsoft.com/en-us/software-download/windows8ISO'
/** Win7 已无零售 ISO 公开页，用软件下载总览 + 说明 */
const MS_WIN7 = 'https://www.microsoft.com/zh-cn/software-download/windows7'
const MS_SOFTWARE_HOME = 'https://www.microsoft.com/zh-cn/software-download/'
const MS_INSIDER = 'https://www.microsoft.com/zh-cn/software-download/windowsinsiderpreviewiso'
/** 批量许可说明（非直链镜像；企业从 M365/经销商获取） */
const MS_LICENSING = 'https://www.microsoft.com/zh-cn/licensing'
const MS_EVAL = 'https://www.microsoft.com/zh-cn/evalcenter/'

function buildEntry(): Entry {
  const sys = selectedSystem.value
  const ch = selectedChannel.value
  const ed = selectedEdition.value

  if (sys === 'Win11') {
    const consumerBase: Entry = {
      title: 'Windows 11',
      subtitle: '与你所爱，更近一步',
      name: `Windows 11（${ch}）· 消费者版`,
      intro: '家庭版、专业版等面向个人与小型工作室。请在微软下载页选择对应版本，按页面提示下载「媒体创建工具」或获取 ISO。',
      tips: [
        '需满足 TPM 2.0、UEFI 与安全启动等安装条件（以微软说明为准）。',
        'Beta/Dev 为预览通道，仅建议体验，办公机请用正式版 23H2/22H2。',
        '同一官方页会随时间更新最新正式镜像，链接始终有效。'
      ],
      filename: ch === 'Beta' || ch === 'Dev'
        ? 'Windows 11 Insider Preview（频道与构建号以页面为准）'
        : 'zh-cn Windows 11 多版本消费者镜像（具体文件名以微软页面为准）',
      howToGet: ch === 'Beta' || ch === 'Dev' ? '加入 Windows 预览体验计划后，在 Insider ISO 页下载' : '在 Win11 下载页选择「下载 Windows 11 磁盘映像 (ISO)」',
      downloadUrl: ch === 'Beta' || ch === 'Dev' ? MS_INSIDER : MS_WIN11,
      extraUrl: ch === 'Beta' || ch === 'Dev' ? MS_WIN11 : undefined,
      extraLabel: ch === 'Beta' || ch === 'Dev' ? 'Win11 正式版下载页' : undefined
    }
    if (ed === 'commercial') {
      return {
        ...consumerBase,
        name: `Windows 11（${ch}）· 商业版 / 批量许可`,
        intro: '企业版、教育版等通常通过批量许可（VL）或 Microsoft 365 获取。个人无法在公开页直接选「企业版 ISO」，需使用组织提供的镜像或 VLSC。',
        tips: [
          'VLSC / 许可服务中心需企业账号。',
          '若仅需评估，可使用微软提供的评估中心虚拟机或试用说明。',
          '预览通道商业镜像策略与消费者相同，以 Insider 页为准。'
        ],
        howToGet: '通过组织批量许可或 Eval Center 获取镜像；公开页仅消费者 ISO',
        downloadUrl: MS_LICENSING,
        extraUrl: ch === 'Beta' || ch === 'Dev' ? MS_INSIDER : MS_WIN11,
        extraLabel: ch === 'Beta' || ch === 'Dev' ? 'Insider ISO' : 'Win11 消费者 ISO 页（对照）'
      }
    }
    return consumerBase
  }

  if (sys === 'Win10') {
    const base: Entry = {
      title: 'Windows 10',
      subtitle: '仍可获得支持与更新（以微软生命周期为准）',
      name: `Windows 10（${ch}）· ${ed === 'consumer' ? '消费者版' : '商业版'}`,
      intro: ed === 'consumer'
        ? '在微软 Win10 下载页可下载媒体创建工具，制作 U 盘或获取 ISO；22H2 等为功能更新代称，实际构建以页面为准。'
        : '企业长期服务渠道（如 LTSC）与批量镜像需通过 VLSC 或授权渠道获取，公开页主要为消费级媒体创建工具。',
      tips: [
        'LTSC 镜像不向个人零售页面直接提供。',
        '建议优先用官方媒体创建工具，避免第三方篡改。',
        '21H2/20H2 等若已结束支持，页面可能引导至最新仍受支持的构建。'
      ],
      filename: `Windows 10 ${ch} x64（以微软当前提供为准）`,
      howToGet: ed === 'consumer' ? 'Win10 下载页 → 立即下载工具 或 ISO' : 'VLSC / 企业授权',
      downloadUrl: ed === 'consumer' ? MS_WIN10 : MS_LICENSING,
      extraUrl: ed === 'consumer' ? undefined : MS_WIN10,
      extraLabel: ed === 'consumer' ? undefined : 'Win10 官方下载页（消费者）'
    }
    return base
  }

  if (sys === 'Win8') {
    return {
      title: 'Windows 8.1',
      subtitle: '微软提供的 ISO 仅覆盖 8.1（Win8 已不推荐）',
      name: 'Windows 8.1 标准版',
      intro: '在微软 Windows 8.1 下载页输入产品密钥后可下载对应版本 ISO。无密钥时部分版本无法从该页直接获取。',
      tips: [
        'Win8 已不再维护，实际可用镜像为 8.1。',
        '安装后需打满更新补丁。',
        '商业版同样走批量许可，不在此公开密钥流程内。'
      ],
      filename: 'Windows 8.1 单语言/多版本（取决于密钥）',
      howToGet: '输入合法 8.1 密钥 → 选择语言 → 下载 64/32 位 ISO',
      downloadUrl: MS_WIN81,
      extraUrl: MS_WIN81_EN,
      extraLabel: '英文站 8.1 ISO（备用）'
    }
  }

  // Win7
  return {
    title: 'Windows 7',
    subtitle: '已结束主流支持，仅特殊场景使用',
    name: 'Windows 7 SP1 与补丁说明',
    intro: 'Win7 已结束支持；微软软件下载页提供说明与更新资源，完整安装需自备介质或企业授权。消费者请优先 Win10/11 官方页。',
    tips: [
      '新装机强烈建议 Win10/11。',
      '若必须 Win7，请确保离线环境或隔离，安全风险高。',
      '商业版镜像仅通过批量许可。'
    ],
    filename: 'Windows 7 SP1 更新补丁（KB4474419 等，见下载中心说明）',
    howToGet: ed === 'consumer' ? '打开下方 Win7 说明页；完整 ISO 需合法渠道' : 'Eval Center 或批量许可',
    downloadUrl: MS_WIN7,
    extraUrl: ed === 'commercial' ? MS_EVAL : MS_SOFTWARE_HOME,
    extraLabel: ed === 'commercial' ? '评估中心（企业试用）' : '软件下载总览'
  }
}

const current = computed(buildEntry)

function copyDownloadLink() {
  const url = current.value.downloadUrl
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('已复制官方下载页链接')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}
</script>

<style scoped>
.system-page { width: 100%; max-width: 1000px; margin: 0 auto; box-sizing: border-box; }
.banner-card { margin-bottom: 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.banner-content { text-align: center; padding: 40px 0; }
.banner-content h1 { margin: 0 0 8px; font-size: 32px; }
.banner-content p { margin: 0; font-size: 16px; opacity: 0.9; }
.select-card { margin-bottom: 20px; }
.select-row { display: flex; flex-direction: column; gap: 20px; }
.select-group { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; }
.select-group label { width: 80px; font-weight: 600; flex-shrink: 0; }
.info-card { margin-bottom: 20px; }
.intro-block { margin-bottom: 16px; }
.intro-block h3 { margin: 0 0 8px; font-size: 18px; }
.intro-text { margin: 0 0 12px; line-height: 1.65; color: #606266; }
.tips { margin: 0; padding-left: 20px; color: #606266; line-height: 1.6; }
.meta-desc { margin-top: 16px; }
.download-area { margin-top: 20px; text-align: center; }
.download-area .el-button + .el-button { margin-left: 12px; }
.extra-link { margin-top: 12px; font-size: 14px; color: #606266; }
</style>
