<template>
  <div class="tcp-connection-info">
    <!-- TCP杩炴帴淇℃伅灞曠ず -->
    <div class="connection-info-section">
      <div class="section-header">
        <a-icon type="link" style="color: #1890ff; margin-right: 8px;"/>
        <span class="section-title">TCP杩炴帴淇℃伅</span>
      </div>

      <!-- 杩炴帴鏂瑰紡閫夋嫨 -->
      <div v-if="connectionInfo" class="connection-mode-selector">
        <div class="selector-title">
          <a-icon type="setting" style="color: #666; margin-right: 6px;"/>
          <span>杩炴帴鏂瑰紡閫夋嫨</span>
        </div>
        <div class="selector-content">
          <a-radio-group v-model="currentConnectionMode" @change="onConnectionModeChange">
            <a-radio-button value="server" :disabled="!connectionInfo.network.enabled">
              <a-icon type="cloud-server" style="margin-right: 4px;"/>
              {{ getPlatformTitle() }}
            </a-radio-button>
            <a-radio-button value="sni" v-if="product.thirdPlatform === 'tcp'">
              <a-icon type="global" style="margin-right: 4px;"/>
              SNI鍩熷悕锛堝ぇ閮ㄥ垎璁惧涓嶆敮鎸侊級
            </a-radio-button>
          </a-radio-group>
          <!-- <a-button 
            type="default" 
            size="small" 
            @click="showServerManagementModal"
            style="margin-left: 12px;"
            v-if="currentConnectionMode === 'server'"
          >
            <a-icon type="tool" style="margin-right: 4px;"/>
            绠＄悊{{ getPlatformTitle() }}鏈嶅姟绔?          </a-button> -->
        </div>

        <!-- 杩炴帴鏂瑰紡璇存槑 -->
        <div class="connection-mode-description">
          <div class="mode-item">
            <a-icon type="cloud-server" style="color: #1890ff; margin-right: 8px;"/>
            <div class="mode-info">
              <div class="mode-name">{{ getPlatformTitle() }}鏈嶅姟绔?/div>
              <div class="mode-desc">閫氳繃{{
                  getPlatformTitle()
                }}鏈嶅姟绔粍浠惰繛鎺ワ紝闇€閰嶇疆鍏佽杩炴帴鐨処P鍦板潃鍜岀鍙ｏ紝璁惧杩炴帴鍒版湇鍔＄
              </div>
            </div>
          </div>
          <div class="mode-item" v-if="product.thirdPlatform === 'tcp'">
            <a-icon type="global" style="color: #52c41a; margin-right: 8px;"/>
            <div class="mode-info">
              <div class="mode-name">SNI鍩熷悕锛堝ぇ閮ㄥ垎璁惧涓嶆敮鎸侊級</div>
              <div class="mode-desc">浣跨敤TLS
                SNI鏂瑰紡锛屽煙鍚嶆牸寮忎负锛歱roductKey.tcp.liexiot.cc:38883锛屾敮鎸佸姞瀵嗕紶杈擄紝鎵€鏈塗CP浜у搧鍧囬粯璁ゆ敮鎸佽鏂瑰紡杩炴帴
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 褰撳墠杩炴帴淇℃伅灞曠ず -->
      <div v-if="connectionInfo" class="current-connection-display">
        <div class="current-connection-header">
          <div class="connection-status">
            <a-icon :type="getCurrentConnectionIcon()" :style="{ color: getCurrentConnectionColor() }"/>
            <span class="status-text">{{ getCurrentConnectionTitle() }}</span>
            <a-badge v-if="currentConnectionMode === 'server'"
                     :status="connectionInfo.network.state ? 'success' : 'default'"
                     :text="connectionInfo.network.state ? '杩愯涓? : '宸插仠姝?"/>
          </div>
        </div>

        <!-- 褰撳墠杩炴帴璇︾粏淇℃伅 -->
        <div class="connection-details">
          <a-descriptions :column="1" size="small" bordered>
            <a-descriptions-item label="杩炴帴鏂瑰紡">
              {{ getCurrentConnectionInfo().connectionType }}
            </a-descriptions-item>
            <a-descriptions-item label="鍏佽鍦板潃">
              {{ getCurrentConnectionInfo().host || '鏈厤缃? }}
            </a-descriptions-item>
            <a-descriptions-item label="绔彛">
              {{ getCurrentConnectionInfo().port || '鏈厤缃? }}
            </a-descriptions-item>
            <a-descriptions-item label="閰嶇疆璇存槑">
              {{ getCurrentConnectionInfo().description || '璇峰Ε鍠勪繚绠¤繛鎺ヤ俊鎭紝娉ㄦ剰瀹夊叏淇濆瘑' }}
            </a-descriptions-item>
          </a-descriptions>
        </div>
      </div>

      <!-- 鍔犺浇涓姸鎬?-->
      <div v-else class="loading-connection">
        <a-spin size="large">
          <div class="loading-text">姝ｅ湪鍔犺浇{{ getPlatformTitle() }}杩炴帴淇℃伅...</div>
        </a-spin>
      </div>
    </div>

    <!-- 鏈嶅姟绔鐞嗗脊绐?-->
    <a-modal
      :title="`${getPlatformTitle()}鏈嶅姟绔鐞哷"
      :visible="serverManagementModalVisible"
      @cancel="closeServerManagementModal"
      :footer="null"
      width="900px"
      :destroyOnClose="true"
    >
      <div class="server-management-modal">
        <!-- 褰撳墠缁戝畾鐘舵€?-->
        <div class="current-binding-status">
          <div class="status-header">
            <a-icon type="info-circle" style="color: #1890ff; margin-right: 8px;"/>
            <span>褰撳墠缁戝畾鐘舵€?/span>
          </div>
          <div v-if="product.networkUnionId" class="bound-status">
            <a-alert
              :message="`宸查厤缃?{getPlatformTitle()}鏈嶅姟绔痐"
              :description="`褰撳墠浜у搧宸查厤缃?{getPlatformTitle()}鏈嶅姟绔紝鎺ュ叆鏍囪瘑锛?{product.networkUnionId}`"
              type="success"
              show-icon
              style="margin-bottom: 16px"
            />
            <div v-if="boundComponent" class="bound-component-info">
              <a-descriptions :column="2" size="small" bordered>
                <a-descriptions-item label="缁勪欢鍚嶇О">
                  {{ boundComponent.name }}
                </a-descriptions-item>
                <a-descriptions-item label="缁勪欢绫诲瀷">
                  {{ getComponentTypeLabel(boundComponent.type) }}
                </a-descriptions-item>
                <a-descriptions-item :label="$t('common.running.status')">
                  <a-badge :status="boundComponent.running ? 'success' : 'default'"/>
                  {{ boundComponent.running ? '杩愯涓? : '宸插仠姝? }}
                </a-descriptions-item>
                <a-descriptions-item label="鎿嶄綔">
                  <a-space>
                    <a-button type="default" size="small" @click="viewComponentDetail">
                      鏌ョ湅璇︽儏
                    </a-button>
                    <a-button type="danger" size="small" @click="unbindComponent" :loading="unbinding">
                      瑙ｇ粦缁勪欢
                    </a-button>
                  </a-space>
                </a-descriptions-item>
              </a-descriptions>
            </div>
          </div>
          <div v-else class="unbound-status">
            <a-alert
              :message="`鏈厤缃?{getPlatformTitle()}鏈嶅姟绔痐"
              :description="`褰撳墠浜у搧鏈厤缃?{getPlatformTitle()}鏈嶅姟绔紝鎮ㄥ彲浠ラ€夋嫨涓嬫柟宸查厤缃畬鏁翠笖鍚姩鐘舵€佺殑${getPlatformTitle()}鏈嶅姟绔粍浠惰繘琛岀粦瀹歚"
              type="info"
              show-icon
            />
          </div>
        </div>

        <!-- 鏈嶅姟绔粍浠跺垪琛?-->
        <div class="component-selection">
          <div class="selection-header">
            <h4>鍙敤{{ getPlatformTitle() }}鏈嶅姟绔粍浠讹紙宸查厤缃笖鍚姩锛?/h4>
            <a-button
              type="primary"
              icon="reload"
              size="small"
              @click="loadComponentList"
              :loading="loading"
            >
              鍒锋柊鍒楄〃
            </a-button>
          </div>

          <a-spin :spinning="loading">
            <div v-if="!componentList || componentList.length === 0" class="empty-state">
              <a-empty
                :description="`鏆傛棤鍙敤鐨?{getPlatformTitle()}鏈嶅姟绔粍浠讹紙闇€瑕侀厤缃畬鏁翠笖鍚姩鐘舵€侊級`"
                :image="emptyImage"
              >
                <a-button type="primary" @click="goToCreate">
                  鍒涘缓{{ getPlatformTitle() }}鏈嶅姟绔粍浠?                </a-button>
              </a-empty>
            </div>

            <div v-else class="component-grid">
              <a-card
                v-for="item in filteredComponentList"
                :key="item.id"
                hoverable
                class="network-card"
                :class="{ 'selected': selectedComponent && selectedComponent.id === item.id }"
                @click="selectComponent(item)"
              >
                <div class="card-header">
                  <span style="display:flex;align-items:center;">
                    <a-badge :status="item.running ? 'success' : 'default'"
                             :class="{ 'breath-badge': item.running }"
                             style="margin-right:12px;font-size:18px;line-height:1;"/>
                  </span>
                  <a class="card-title">
                    {{ item.name }}
                  </a>
                </div>

                <div class="card-body">
                  <div class="card-row">
                    <a-icon type="cloud-server" style="margin-right:4px;"/>
                    鏈嶅姟鍦板潃锛?                    <a-tooltip :title="getConfigValue(item, 'host')">{{
                        getConfigValue(item, 'host')
                      }}
                    </a-tooltip>
                  </div>
                  <div class="card-row">
                    <a-icon type="key" style="margin-right:4px;"/>
                    鏍囪瘑锛歿{ item.unionId }}
                  </div>
                  <div class="card-row">
                    <a-icon type="poweroff" style="margin-right:4px;"/>
                    {{$t('common.status')}}锛?                    <span :class="getStatusClass(item)">
                      {{ getStatusText(item) }}
                    </span>
                  </div>
                </div>

                <div class="card-actions">
                  <div class="action-btn bind-btn"
                       @click.stop="bindComponent(item)"
                       :class="{ disabled: product.networkUnionId === item.unionId }">
                    <a-icon type="link"/>
                  </div>
                  <div class="action-btn edit-btn"
                       @click.stop="viewComponentDetail(item)"
                       v-hasPermi="['network:tcp:edit']">
                    <a-icon type="edit"/>
                  </div>
                </div>
              </a-card>
            </div>
          </a-spin>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script>
import {listNetwork} from '@/api/system/network'
import {getProductConnectInfo, updateProductNetworkUnionId} from '@/api/system/dev/product'
import {parseTime} from '@/utils/ruoyi'

export default {
  name: 'TcpConnectionInfo',
  props: {
    product: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      loading: false,
      binding: false,
      unbinding: false,
      componentList: [],
      selectedComponent: null,
      boundComponent: null,
      emptyImage: 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNDEiIHZpZXdCb3g9IjAgMCA2NCA0MSIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHBhdGggZD0iTTMyIDQwQzQ0LjA5MDkgNDAgNTQgMzAuMDkwOSA1NCAxOEM1NCA1LjkwOTEgNDQuMDkwOSAtNCAzMiAtNEMxOS45MDkxIC00IDEwIDUuOTA5MSAxMCAxOEMxMCAzMC4wOTA5IDE5LjkwOTEgNDAgMzIgNDBaIiBmaWxsPSIjRjVGNUY1Ii8+CjxwYXRoIGQ9Ik0zMiAzNkM0Mi4wNTg5IDM2IDUwIDI4LjA1ODkgNTAgMThDNTAgNy45NDExIDQyLjA1ODkgMCAzMiAwQzIxLjk0MTEgMCAxNCA3Ljk0MTEgMTQgMThDMTQgMjguMDU4OSAyMS45NDExIDM2IDMyIDM2WiIgZmlsbD0iI0YwRjBGMCIvPgo8cGF0aCBkPSJNMzIgMjhDMzYuNDE4MyAyOCA0MCAyNC40MTgzIDQwIDIwQzQwIDE1LjU4MTcgMzYuNDE4MyAxMiAzMiAxMkMyNy41ODE3IDEyIDI0IDE1LjU4MTcgMjQgMjBDMjQgMjQuNDE4MyAyNy41ODE3IDI4IDMyIDI4WiIgZmlsbD0iI0YwRjBGMCIvPgo8L3N2Zz4K',
      // 杩炴帴淇℃伅鐩稿叧
      connectionInfo: null,
      // 褰撳墠杩炴帴妯″紡锛?sni' 鎴?'server'
      currentConnectionMode: 'sni',
      // TCP鏈嶅姟绔鐞嗗脊绐?      serverManagementModalVisible: false
    }
  },
  watch: {
    product: {
      handler(newProduct) {
        if (newProduct.networkUnionId) {
          this.loadBoundComponent()
        } else {
          this.boundComponent = null
          this.loadComponentList()
        }
        this.loadConnectionInfo()
      },
      immediate: true
    }
  },
  created() {
    if (this.product.networkUnionId) {
      this.loadBoundComponent()
    } else {
      this.loadComponentList()
    }
  },
  computed: {
    /** 杩囨护宸查厤缃笖鍚姩鐨勭粍浠跺垪琛?*/
    filteredComponentList() {
      if (!this.componentList || !Array.isArray(this.componentList)) {
        return []
      }
      return this.componentList.filter(item => this.isTcpConfigured(item) && item.running)
    }
  },
  methods: {
    parseTime,
    /** 鑾峰彇骞冲彴鏍囬 */
    getPlatformTitle() {
      if (this.product.thirdPlatform === 'tcp') {
        return 'TCP'
      }
      if (this.product.thirdPlatform === 'udp') {
        return 'UDP'
      }
      return '缃戠粶'
    },
    /** 鑾峰彇缁勪欢绫诲瀷鏍囩 */
    getComponentTypeLabel(type) {
      if (type === 'TCP_CLIENT') {
        return 'TCP瀹㈡埛绔?
      }
      if (type === 'TCP_SERVER') {
        return 'TCP鏈嶅姟绔?
      }
      if (type === 'UDP') {
        return 'UDP鏈嶅姟'
      }
      return type
    },
    /** 閫氱敤閰嶇疆鍊艰幏鍙栨柟娉?*/
    getConfigValue(component, key, defaultValue = null) {
      try {
        const config = JSON.parse(component.configuration)
        return config[key] || defaultValue
      } catch (error) {
        return null
      }
    },
    /** 鍔犺浇缁勪欢鍒楄〃 */
    async loadComponentList() {
      this.loading = true
      try {
        const types = this.product.thirdPlatform === 'tcp' ? ['TCP_SERVER'] : ['UDP']
        const response = await listNetwork({
          pageNum: 1,
          pageSize: 100,
          type: types
        })
        this.componentList = response.rows || []
      } catch (error) {
        this.$message.error('鍔犺浇缁勪欢鍒楄〃澶辫触锛? + (error.message || error))
      } finally {
        this.loading = false
      }
    },
    /** 閫夋嫨缁勪欢 */
    selectComponent(component) {
      this.selectedComponent = component
    },
    /** 缁戝畾缁勪欢 */
    async bindComponent(component) {
      this.binding = true
      try {
        await updateProductNetworkUnionId({
          id: this.product.id,
          networkUnionId: component.unionId
        })
        this.$message.success('缁戝畾鎴愬姛')
        this.$emit('refresh')
        await this.loadConnectionInfo()
        this.closeServerManagementModal()
      } catch (error) {
        this.$message.error('缁戝畾澶辫触锛? + (error.message || error))
      } finally {
        this.binding = false
      }
    },
    /** 瑙ｇ粦缁勪欢 */
    async unbindComponent() {
      this.$confirm({
        title: '纭瑙ｇ粦',
        content: `纭畾瑕佽В缁戝綋鍓?{this.getPlatformTitle()}鏈嶅姟绔粍浠跺悧锛熻В缁戝悗浜у搧灏嗘棤娉曚娇鐢?{this.getPlatformTitle()}鏈嶅姟绔繛鎺ュ姛鑳姐€俙,
        onOk: async () => {
          this.unbinding = true
          try {
            await updateProductNetworkUnionId({
              id: this.product.id,
              networkUnionId: ''
            })
            this.$message.success('瑙ｇ粦鎴愬姛')
            this.$emit('refresh')
            await this.loadConnectionInfo()
            this.closeServerManagementModal()
          } catch (error) {
            this.$message.error('瑙ｇ粦澶辫触锛? + (error.message || error))
          } finally {
            this.unbinding = false
          }
        }
      })
    },
    /** 鏌ョ湅缁勪欢璇︽儏 */
    viewComponentDetail(item) {
      if (!item) {
        return
      }
      this.$router.push(`/system/network/tcp/detail/${item.id}`)
    },
    /** 璺宠浆鍒板垱寤洪〉闈?*/
    goToCreate() {
      this.$router.push('/system/network/tcp')
    },
    /** 鍔犺浇宸茬粦瀹氱粍浠朵俊鎭?*/
    async loadBoundComponent() {
      if (!this.product.networkUnionId) {
        this.boundComponent = null
        return
      }

      this.loading = true
      try {
        const response = await listNetwork({
          pageNum: 1,
          pageSize: 100,
          unionId: this.product.networkUnionId
        })

        if (response.rows && response.rows.length > 0) {
          this.boundComponent = response.rows[0]
        } else {
          if (this.componentList && this.componentList.length > 0) {
            this.boundComponent = this.componentList.find(
              item => item.unionId === this.product.networkUnionId
            )
          }
        }
      } catch (error) {
        console.error('鍔犺浇宸茬粦瀹氱粍浠跺け璐ワ細', error)
        this.$message.error('鍔犺浇宸茬粦瀹氱粍浠朵俊鎭け璐?)
      } finally {
        this.loading = false
      }
    },
    /** 鍔犺浇杩炴帴淇℃伅 */
    async loadConnectionInfo() {
      if (!this.product.productKey) {
        return
      }

      try {
        const response = await getProductConnectInfo(this.product.productKey)
        if (response.code === 200 || response.code === 0) {
          this.connectionInfo = response.data
          this.initConnectionMode()
        } else {
          this.$message.error('鍔犺浇杩炴帴淇℃伅澶辫触锛? + response.msg)
        }
      } catch (error) {
        this.$message.error('鍔犺浇杩炴帴淇℃伅澶辫触锛? + error.message)
      }
    },

    /** 鍒濆鍖栬繛鎺ユā寮?*/
    initConnectionMode() {
      if (!this.connectionInfo) return

      // 榛樿閫夋嫨鏈嶅姟绔紝濡傛灉鏈嶅姟绔笉鍙敤涓旀槸TCP鍗忚锛屽垯閫夋嫨SNI
      if (this.product.networkUnionId && this.connectionInfo.network.enabled) {
        this.currentConnectionMode = 'server'
      } else if (this.product.thirdPlatform === 'tcp') {
        this.currentConnectionMode = 'sni'
      } else {
        this.currentConnectionMode = 'server'
      }
    },

    /** 杩炴帴妯″紡鍒囨崲 */
    onConnectionModeChange(e) {
      this.currentConnectionMode = e.target.value
    },

    /** 鑾峰彇褰撳墠杩炴帴淇℃伅 */
    getCurrentConnectionInfo() {
      if (!this.connectionInfo) return {}

      if (this.currentConnectionMode === 'server' && this.connectionInfo.network.enabled) {
        // 鏈嶅姟绔繛鎺ヤ俊鎭?        const config = this.getConfigValue(this.boundComponent, 'allowedAddresses')
        return {
          connectionType: `${this.getPlatformTitle()}鏈嶅姟绔痐,
          host: this.connectionInfo.network.host,
          port: this.connectionInfo.network.port,
          allowedAddresses: config || '鏈厤缃?,
          description: `璇锋敞鎰忎繚鎶ょ鍙ｅ畨鍏紝閬垮厤琚伓鎰忎娇鐢╜
        }
      } else {
        // SNI杩炴帴淇℃伅锛堜粎TCP锛?        return {
          connectionType: this.connectionInfo.builtin.connectionType,
          host: this.connectionInfo.builtin.host,
          port: this.connectionInfo.builtin.port,
          description: this.connectionInfo.builtin.description
        }
      }
    },

    /** 鑾峰彇褰撳墠杩炴帴鍥炬爣 */
    getCurrentConnectionIcon() {
      if (this.currentConnectionMode === 'server') {
        return 'cloud-server'
      } else {
        return 'global'
      }
    },

    /** 鑾峰彇褰撳墠杩炴帴棰滆壊 */
    getCurrentConnectionColor() {
      if (this.currentConnectionMode === 'server') {
        return '#1890ff'
      } else {
        return '#52c41a'
      }
    },

    /** 鑾峰彇褰撳墠杩炴帴鏍囬 */
    getCurrentConnectionTitle() {
      if (this.currentConnectionMode === 'server' && this.connectionInfo && this.connectionInfo.network.enabled) {
        return `${this.getPlatformTitle()} (${this.connectionInfo.network.name})`
      } else {
        return 'SNI鍩熷悕锛堝ぇ閮ㄥ垎璁惧涓嶆敮鎸侊級'
      }
    },

    /** 鏄剧ずTCP鏈嶅姟绔鐞嗗脊绐?*/
    showServerManagementModal() {
      this.serverManagementModalVisible = true
      if (!this.componentList || this.componentList.length === 0) {
        this.loadComponentList()
      }
    },

    /** 鍏抽棴TCP鏈嶅姟绔鐞嗗脊绐?*/
    closeServerManagementModal() {
      this.serverManagementModalVisible = false
      this.selectedComponent = null
    },


    /** 妫€鏌CP閰嶇疆鏄惁瀹屾暣 */
    isTcpConfigured(item) {
      if (!item.configuration) {
        // console.log('isTcpConfigured: 鏃犻厤缃俊鎭?, item)
        return false
      }
      try {
        const config = typeof item.configuration === 'string'
          ? JSON.parse(item.configuration)
          : item.configuration

        // console.log('isTcpConfigured: 瑙ｆ瀽鍚庣殑閰嶇疆', config)
        // console.log('isTcpConfigured: host=', config.host, 'port=', config.port)

        const isConfigured = !!(config.host && config.port)
        // console.log('isTcpConfigured: 閰嶇疆瀹屾暣=', isConfigured)

        return isConfigured
      } catch (e) {
        // console.log('isTcpConfigured: 閰嶇疆瑙ｆ瀽澶辫触', e, item.configuration)
        return false
      }
    },

    /** 鑾峰彇鐘舵€佹枃鏈?*/
    getStatusText(item) {
      // console.log('getStatusText: 妫€鏌ョ姸鎬?, {
      //   running: item.running,
      //   state: item.state,
      //   configuration: item.configuration
      // })

      if (item.running) {
        // console.log('getStatusText: 杩斿洖杩愯涓?)
        return '杩愯涓?
      } else if (this.isTcpConfigured(item)) {
        // console.log('getStatusText: 杩斿洖宸插仠姝?)
        return '宸插仠姝?
      } else {
        // console.log('getStatusText: 杩斿洖鏈厤缃?)
        return '鏈厤缃?
      }
    },

    /** 鑾峰彇鐘舵€佹牱寮忕被 */
    getStatusClass(item) {
      if (item.running) {
        return 'status-running'
      } else if (this.isTcpConfigured(item)) {
        return 'status-stopped'
      } else {
        return 'status-unconfigured'
      }
    }
  }
}
</script>

<style lang="less" scoped>
.tcp-connection-info {
  .section-header {
    display: flex;
    align-items: center;
    margin-bottom: 16px;

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: #1a202c;
    }
  }

  .connection-info-section {
    margin-bottom: 32px;
    padding: 20px;
    background: #fafafa;
    border-radius: 8px;
    border: 1px solid #e8e8e8;

    .connection-mode-selector {
      margin-bottom: 20px;
      padding: 16px;
      background: #ffffff;
      border-radius: 6px;
      border: 1px solid #e8e8e8;

      .selector-title {
        display: flex;
        align-items: center;
        margin-bottom: 12px;
        font-size: 14px;
        font-weight: 600;
        color: #333;
      }

      .selector-content {
        display: flex;
        align-items: center;
        justify-content: space-between;
      }

      .connection-mode-description {
        margin-top: 16px;
        padding: 12px;
        background: #f8f9fa;
        border-radius: 6px;
        border: 1px solid #e8e8e8;

        .mode-item {
          display: flex;
          align-items: flex-start;
          margin-bottom: 8px;

          &:last-child {
            margin-bottom: 0;
          }

          .mode-info {
            flex: 1;

            .mode-name {
              font-size: 13px;
              font-weight: 600;
              color: #333;
              margin-bottom: 2px;
            }

            .mode-desc {
              font-size: 12px;
              color: #666;
              line-height: 1.4;
            }
          }
        }
      }

      .ant-radio-group {
        .ant-radio-button-wrapper {
          border-radius: 4px;
          margin-right: 8px;

          &:hover {
            border-color: #1890ff;
            color: #1890ff;
          }

          &.ant-radio-button-wrapper-checked {
            background: #1890ff;
            border-color: #1890ff;
            color: #ffffff;

            &:hover {
              background: #40a9ff;
              border-color: #40a9ff;
            }
          }

          &.ant-radio-button-wrapper-disabled {
            opacity: 0.5;
            cursor: not-allowed;
          }
        }
      }
    }

    .current-connection-display {
      .current-connection-header {
        margin-bottom: 16px;

        .connection-status {
          display: flex;
          align-items: center;
          padding: 12px 16px;
          background: linear-gradient(135deg, #f6ffed 0%, #ffffff 100%);
          border-radius: 6px;
          border: 1px solid #b7eb8f;

          .status-text {
            margin-left: 8px;
            font-size: 16px;
            font-weight: 600;
            color: #333;
          }

          .ant-badge {
            margin-left: 12px;
          }
        }
      }

      .connection-details {
        .ant-descriptions {
          background: #ffffff;
          border-radius: 6px;
        }
      }
    }

    .loading-connection {
      text-align: center;
      padding: 40px 0;

      .loading-text {
        margin-top: 16px;
        color: #666;
      }
    }
  }
}

// 缃戠粶绠＄悊寮圭獥鏍峰紡
.server-management-modal {
  .current-binding-status {
    margin-bottom: 24px;

    .status-header {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      font-size: 14px;
      font-weight: 600;
      color: #333;
    }

    .bound-component-info {
      .ant-descriptions {
        background: #fafafa;
        border-radius: 6px;
      }
    }
  }

  .component-selection {
    .selection-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      h4 {
        margin: 0;
        font-size: 16px;
        font-weight: 600;
        color: #1a202c;
      }
    }

    .empty-state {
      padding: 40px 0;
      text-align: center;
    }

    .component-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 16px;

      .network-card {
        margin-bottom: 16px;
        border-radius: 8px;
        box-shadow: 0 2px 8px #f0f1f2;
        transition: box-shadow 0.2s;
        position: relative;
        padding-bottom: 8px;
        cursor: pointer;

        &:hover {
          box-shadow: 0 4px 16px #e6f7ff;
        }

        &.selected {
          border-color: #1890ff;
          box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
        }

        .card-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          font-size: 16px;
          font-weight: bold;
          margin-bottom: 8px;
        }

        .card-title {
          margin-left: 8px;
          cursor: pointer;
          color: #1890ff;
          transition: color 0.2s;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          display: block;
          flex: 1;

          &:hover {
            color: #40a9ff;
          }
        }

        .card-body {
          margin: 12px 0 8px 0;
        }

        .card-row {
          font-size: 13px;
          color: #666;
          margin-bottom: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .card-actions {
          display: flex;
          gap: 12px;
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid #f0f0f0;
          justify-content: center;
          align-items: center;
        }

        .action-btn {
          width: 36px;
          height: 36px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all 0.2s ease;
          border: 1px solid #e8e8e8;
          font-size: 16px;
          background: #ffffff;

          &:hover {
            transform: translateY(-1px);
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          }

          &.disabled {
            opacity: 0.3;
            cursor: not-allowed;

            &:hover {
              transform: none;
              box-shadow: none;
            }
          }
        }

        .bind-btn {
          color: #52c41a;

          &:hover:not(.disabled) {
            background: #f6ffed;
            border-color: #b7eb8f;
            color: #52c41a;
          }
        }

        .edit-btn {
          color: #0958d9;

          &:hover:not(.disabled) {
            background: #e6f7ff;
            border-color: #91d5ff;
            color: #1890ff;
          }
        }
      }
    }
  }
}

.breath-badge {
  animation: breath-scale 1.2s infinite ease-in-out;
}

@keyframes breath-scale {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

// 鐘舵€佹牱寮?.status-running {
  color: #52c41a;
  font-weight: 500;
}

.status-stopped {
  color: #fa8c16;
  font-weight: 500;
}

.status-unconfigured {
  color: #999;
  font-weight: 500;
}
</style>

