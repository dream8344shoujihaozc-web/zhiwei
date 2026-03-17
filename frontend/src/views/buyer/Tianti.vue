<template>
  <div class="tianti-page page-wrap">
    <el-card shadow="never" class="header-card">
      <h1>电脑硬件天梯图</h1>
      <p>CPU和显卡性能排行榜，数据仅供参考</p>
    </el-card>
    <el-card shadow="never" class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="CPU天梯图" name="cpu">
          <div class="ladder-container">
            <div class="ladder-column">
              <div class="brand-header intel">Intel</div>
              <div v-for="(item, idx) in cpuIntel" :key="idx" class="ladder-item intel-item" :style="{ top: (idx * 60) + 'px' }">
                {{ item }}
              </div>
            </div>
            <div class="ladder-column">
              <div class="brand-header amd">AMD</div>
              <div v-for="(item, idx) in cpuAmd" :key="idx" class="ladder-item amd-item" :style="{ top: (idx * 60) + 'px' }">
                {{ item }}
              </div>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="显卡天梯图" name="gpu">
          <div class="ladder-container">
            <div class="ladder-column">
              <div class="brand-header nvidia">NVIDIA</div>
              <div v-for="(item, idx) in gpuNvidia" :key="idx" class="ladder-item nvidia-item" :style="{ top: (idx * 60) + 'px' }">
                {{ item }}
              </div>
            </div>
            <div class="ladder-column">
              <div class="brand-header amd">AMD</div>
              <div v-for="(item, idx) in gpuAmd" :key="idx" class="ladder-item amd-item" :style="{ top: (idx * 60) + 'px' }">
                {{ item }}
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const activeTab = ref('cpu')
const cpuIntel = ref([
  'Intel Core Ultra 9 285K', 'Intel Core i9-14900KS', '13th Gen Intel Core i9-13900KS',
  'Intel Core i9-14900KF', 'Intel Core i9-14900K', '13th Gen Intel Core i9-13900KF',
  '13th Gen Intel Core i9-13900K', 'Intel Core Ultra 7 265K', 'Intel Core Ultra 7 265KF',
  'Intel Core i7-14700K', 'Intel Core i7-13700K', 'Intel Core i5-14600K'
])
const cpuAmd = ref([
  'AMD Ryzen Threadripper 7980X', 'AMD EPYC 9654', 'AMD Ryzen Threadripper 7970X',
  'AMD Ryzen Threadripper PRO 5995WX', 'AMD Ryzen Threadripper PRO 3995WX',
  'AMD Ryzen Threadripper 3990X', 'AMD Ryzen 9 9950X3D', 'AMD Ryzen 9 9950X',
  'AMD Ryzen 9 7950X', 'AMD Ryzen 9 7950X3D', 'AMD Ryzen Threadripper 3970X',
  'AMD Ryzen 9 9900X3D', 'AMD Ryzen 9 7900X', 'AMD Ryzen 7 9800X3D'
])
const gpuNvidia = ref([
  'NVIDIA RTX 5090', 'NVIDIA RTX 5080', 'NVIDIA RTX 4090',
  'NVIDIA RTX 4080 SUPER', 'NVIDIA RTX 4080', 'NVIDIA RTX 4070 Ti SUPER',
  'NVIDIA RTX 4070 Ti', 'NVIDIA RTX 4070 SUPER', 'NVIDIA RTX 4070',
  'NVIDIA RTX 4060 Ti', 'NVIDIA RTX 4060', 'NVIDIA RTX 3090 Ti'
])
const gpuAmd = ref([
  'AMD Radeon RX 7900 XTX', 'AMD Radeon RX 7900 XT', 'AMD Radeon RX 7800 XT',
  'AMD Radeon RX 7700 XT', 'AMD Radeon RX 7600 XT', 'AMD Radeon RX 7600',
  'AMD Radeon RX 6950 XT', 'AMD Radeon RX 6900 XT', 'AMD Radeon RX 6800 XT',
  'AMD Radeon RX 6800', 'AMD Radeon RX 6750 XT', 'AMD Radeon RX 6700 XT'
])

function handleTabChange() {
  // Tab切换处理
}
</script>

<style scoped>
.tianti-page { width: 100%; max-width: 1200px; margin: 0 auto; box-sizing: border-box; }
.header-card { margin-bottom: 20px; text-align: center; }
.header-card h1 { margin: 0 0 8px; font-size: 24px; }
.header-card p { margin: 0; color: #909399; }
.tabs-card { min-height: 600px; }
.ladder-container { display: flex; gap: 40px; justify-content: center; position: relative; min-height: 800px; }
.ladder-column { flex: 1; max-width: 400px; position: relative; }
.brand-header { text-align: center; font-size: 20px; font-weight: 700; padding: 12px; margin-bottom: 20px; border-radius: 8px; }
.brand-header.intel { background: #0066CC; color: #fff; }
.brand-header.amd { background: #ED1C24; color: #fff; }
.brand-header.nvidia { background: #76B900; color: #000; }
.ladder-item { position: absolute; width: 100%; padding: 12px 16px; border-radius: 6px; font-size: 14px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.intel-item { background: #E6F2FF; border-left: 4px solid #0066CC; }
.amd-item { background: #FFE6E6; border-left: 4px solid #ED1C24; }
.nvidia-item { background: #E6FFE6; border-left: 4px solid #76B900; }
</style>
