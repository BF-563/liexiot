<template>
  <div class="app-container">
    <a-card :bordered="false">
      <div class="page-header">
        <div class="header-left">
          <a-button type="text" icon="left" @click="back()" class="back-btn" />
          <div class="page-title">
            <h1>{{ application.appName || '搴旂敤璇︽儏' }}</h1>
          </div>
          <a-tag :color="application.appStatus === 0 ? 'green' : 'red'" style="margin-left: 12px;">
            {{ application.appStatus === 0 ? '鍚敤' : '绂佺敤' }}
          </a-tag>
        </div>
      </div>
      
      <a-spin :spinning="loading" tip="Loading...">
        <!-- 鑷畾涔夋爣绛鹃〉瀵艰埅 -->
        <div class="custom-tabs-container">
          <div class="custom-tabs-nav">
            <div class="custom-tab-item" :class="{ active: activeKey === '1' }" @click="switchTab('1')">
              <a-icon type="info-circle" style="margin-right: 6px;" />
              搴旂敤淇℃伅
            </div>
            <div class="custom-tab-item" :class="{ active: activeKey === '2' }" @click="switchTab('2')">
              <a-icon type="api" style="margin-right: 6px;" />
              鎺ㄩ€侀厤缃?            </div>
            <div class="custom-tab-item" :class="{ active: activeKey === '3' }" @click="switchTab('3')">
              <a-icon type="hdd" style="margin-right: 6px;" />
              璁惧绠＄悊
            </div>
          </div>

          <!-- 鏍囩椤靛唴瀹?-->
          <div class="custom-tab-content">
            <!-- 搴旂敤淇℃伅 -->
            <div v-show="activeKey === '1'" class="tab-pane">
              <div class="device-basic-info">
                <div class="basic-info-header">
                  <h3>鍩虹淇℃伅</h3>
                  <a-button type="link" size="small" @click="$refs.createForm.handleUpdate(undefined, application.appUniqueId)" v-hasPermi="['application:application:edit']">
                    <a-icon type="edit" /> 缂栬緫
                  </a-button>
                </div>
                
                <div class="basic-info-grid three-columns">
                  <div class="info-item">
                    <span class="info-label">搴旂敤鍚嶇О</span>
                    <span class="info-value">{{ application.appName }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">搴旂敤鐘舵€?/span>
                    <a-tag :color="application.appStatus === 0 ? 'green' : 'red'">
                      {{ application.appStatus === 0 ? '鍚敤' : '绂佺敤' }}
                    </a-tag>
                  </div>
                  <div class="info-item">
                    <span class="info-label">鍒涘缓璐﹀彿</span>
                    <span class="info-value">{{ application.unionId }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">鍒涘缓鏃堕棿</span>
                    <span class="info-value">{{ formatDateTime(application.createDate) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">搴旂敤鏍囪瘑</span>
                    <div class="info-value-group">
                      <span class="info-value code">{{ application.appUniqueId }}</span>
                      <a-button type="text" size="small" class="copy-action-btn" @click.stop="copyToClipboard(application.appUniqueId)" title="澶嶅埗">
                        <a-icon type="copy"/>
                      </a-button>
                    </div>
                  </div>
                </div>
                <div v-if="application.remark" class="info-description">
                  <span class="info-label">搴旂敤鎻忚堪</span>
                  <span class="info-value">{{ application.remark }}</span>
                </div>
              </div>

              <!-- 寮€鍙戜俊鎭?-->
              <div class="device-basic-info" style="margin-top: 16px;">
                <div class="basic-info-header">
                  <div class="header-left">
                    <h3>寮€鍙戜俊鎭?/h3>
                    <a-button type="link" size="small" @click="openSdkModal" class="sdk-inline-btn">
                      <a-icon type="code" /> 鏌ョ湅SDK閰嶇疆
                    </a-button>
                  </div>
                  <div class="header-actions">
                    <a-button type="link" size="small" href="https://docs.liexiot.cc/iot/http/java-sdk.html" target="_blank">
                      <a-icon type="book" /> SDK鏂囨。
                    </a-button>
                    <a-button type="link" size="small" @click="showModal" v-hasPermi="['application:application:resetSecret']">
                      <a-icon type="key" /> 閲嶇疆瀵嗛挜
                    </a-button>
                  </div>
                </div>
                
                <div class="dev-info-container">
                  <div class="dev-info-item">
                    <div class="dev-info-label">Client ID</div>
                    <div class="dev-info-value">
                      <span class="code-text">{{ application.appId }}</span>
                      <a-button type="text" size="small" class="copy-action-btn" @click.stop="copyToClipboard(application.appId)" title="澶嶅埗">
                        <a-icon type="copy"/>
                      </a-button>
                    </div>
                  </div>
                  <div class="dev-info-item">
                    <div class="dev-info-label">Client Secret</div>
                    <div class="dev-info-value">
                      <span class="code-text">{{ showAppSecret ? application.appSecret : '********************************' }}</span>
                      <a-button type="text" size="small" class="copy-action-btn" @click.stop="appSecretShow" title="鏄剧ず/闅愯棌">
                        <a-icon :type="showAppSecret ? 'eye-invisible' : 'eye'"/>
                      </a-button>
                      <a-button v-if="showAppSecret" type="text" size="small" class="copy-action-btn" @click.stop="copyToClipboard(application.appSecret)" title="澶嶅埗">
                        <a-icon type="copy"/>
                      </a-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>


            <!-- SDK閰嶇疆绀轰緥宸茬Щ鑷冲脊绐?-->

            <!-- 鎺ㄩ€侀厤缃?-->
            <div v-show="activeKey === '2'" class="tab-pane">
              <div class="device-basic-info">
                <div class="basic-info-header">
                  <h3>鎺ㄩ€佹柟寮忛厤缃?/h3>
                  <a-button type="link" size="small" @click="$refs.createForm.handleDevelopUpdate(undefined, application.appUniqueId, application.appId, unionId)" v-hasPermi="['application:application:edit']">
                    <a-icon type="edit" /> 缂栬緫閰嶇疆
                  </a-button>
                </div>

                <!-- HTTP鎺ㄩ€?-->
                <div v-if="getConfig('http').support !== undefined" class="push-config-section">
                  <div class="config-header">
                    <div class="config-title">
                      <a-icon type="global" style="color: #1890ff; margin-right: 8px;" />
                      <span>HTTP鎺ㄩ€?/span>
                      <a-tag v-if="!hasHttpConfig()" color="orange" style="margin-left: 8px; font-size: 12px;">鏈厤缃?/a-tag>
                      <a-tag v-else color="green" style="margin-left: 8px; font-size: 12px;">宸查厤缃?/a-tag>
                    </div>
                    <a-switch
                      :checked="getConfig('http').enable"
                      :disabled="!getConfig('http').support"
                      @change="(checked) => onHttpEnableChange(checked)"
                      size="small"
                    />
                  </div>
                  <HttpPushConfig
                    v-if="getConfig('http').enable"
                    :config="getConfig('http')"
                    :http-config="getHttpConfig()"
                    @change="onHttpEnableChange"
                  />
                  <div v-if="!hasHttpConfig() && !getConfig('http').enable" class="config-empty-tip">
                    <a-icon type="info-circle" style="color: #faad14; margin-right: 6px;" />
                    <span>璇峰厛閰嶇疆 HTTP 鎺ㄩ€佸湴鍧€鍜屽瘑閽ワ紝鐒跺悗鍐嶅惎鐢?/span>
                  </div>
                </div>

                <!-- MQTT鎺ㄩ€?-->
                <div v-if="getConfig('mqtt').support !== undefined" class="push-config-section">
                  <div class="config-header">
                    <div class="config-title">
                      <a-icon type="cloud" style="color: #52c41a; margin-right: 8px;" />
                      <span>MQTT鎺ㄩ€?/span>
                      <!-- <a-tag color="blue" style="margin-left: 8px; font-size: 12px;">绯荤粺鍐呯疆</a-tag> -->
                    </div>
                    <a-switch
                      :checked="getConfig('mqtt').enable"
                      :disabled="!getConfig('mqtt').support"
                      @change="(checked) => onMqttEnableChange(checked)"
                      size="small"
                    />
                  </div>
                  <MQTTPushConfig
                    v-if="getConfig('mqtt').enable"
                    :config="getConfig('mqtt')"
                    :mqtt-config="getMQTTConfig()"
                    @change="onMqttEnableChange"
                  />
                </div>

                <!-- RocketMQ鎺ㄩ€?-->
                <div v-if="getConfig('rocketmq').support !== undefined" class="push-config-section">
                  <div class="config-header">
                    <div class="config-title">
                      <a-icon type="cluster" style="color: #fa8c16; margin-right: 8px;" />
                      <span>RocketMQ鎺ㄩ€?/span>
                    </div>
                    <a-switch
                      :checked="getConfig('rocketmq').enable"
                      :disabled="!getConfig('rocketmq').support"
                      @change="onRocketMQEnableChange"
                      size="small"
                    />
                  </div>
                  <RocketMQPushConfig
                    v-if="getConfig('rocketmq').enable"
                    :config="getConfig('rocketmq')"
                    :rocket-m-q-config="getRocketMQConfig()"
                    @change="onRocketMQEnableChange"
                  />
                </div>

                <!-- JDBC鎺ㄩ€?-->
                <div v-if="getConfig('jdbc').support !== undefined" class="push-config-section">
                  <div class="config-header">
                    <div class="config-title">
                      <a-icon type="database" style="color: #722ed1; margin-right: 8px;" />
                      <span>JDBC鎺ㄩ€?/span>
                    </div>
                    <a-switch
                      :checked="getConfig('jdbc').enable"
                      :disabled="!getConfig('jdbc').support"
                      @change="onJDBCEnableChange"
                      size="small"
                    />
                  </div>
                  <JDBCPushConfig
                    v-if="getConfig('jdbc').enable"
                    :config="getConfig('jdbc')"
                    :jdbc-config="getJDBCConfig()"
                    @change="onJDBCEnableChange"
                  />
                </div>

                <!-- 鏈厤缃姸鎬?-->
                <div v-if="!hasAnyConfig()" class="empty-tip">
                  <a-empty description="鏆傛棤鎺ㄩ€侀厤缃?>
                    <a-button type="primary" @click="$refs.createForm.handleDevelopUpdate(undefined, application.appUniqueId, application.appId, unionId)">
                      <a-icon type="plus" />
                      閰嶇疆鎺ㄩ€佹柟寮?                    </a-button>
                  </a-empty>
                </div>
              </div>
            </div>

            <!-- 璁惧绠＄悊 -->
            <div v-show="activeKey === '3'" class="tab-pane">
              <device-bind ref="deviceBind" :appUniqueId="appUniqueId"/>
            </div>
          </div>
        </div>
      </a-spin>

      <!-- 閲嶇疆瀵嗛挜纭寮圭獥 -->
      <a-modal
        v-model="modalVisible"
        title="鈿狅笍 閲嶇疆瀵嗛挜纭"
        @ok="handleReset(application)"
        @cancel="modalCancel"
        width="600px"
        :ok-button-props="{ danger: true }"
        :ok-text="'纭閲嶇疆'"
        :cancel-text="'鍙栨秷'"
      >
        <div class="reset-confirm">
          <div class="warning-header">
            <a-icon type="exclamation-circle" class="warning-icon"/>
            <h4 class="warning-title">纭閲嶇疆搴旂敤瀵嗛挜锛?/h4>
          </div>

          <div class="risk-warning">
            <div class="risk-title">
              <a-icon type="warning" class="risk-icon"/>
              <span>鎿嶄綔椋庨櫓鎻愮ず</span>
            </div>
            <ul class="risk-list">
              <li>褰撳墠瀵嗛挜灏嗙珛鍗冲け鏁堬紝鎵€鏈変娇鐢ㄦ棫瀵嗛挜鐨勮繛鎺ュ皢琚柇寮€</li>
              <li>宸插惎鐢ㄧ殑MQTT鎺ㄩ€侀厤缃皢鍙楀埌褰卞搷锛岃闃呮秷鎭彲鑳芥棤娉曟甯告帴鏀?/li>
              <li>闇€瑕侀噸鏂伴厤缃墍鏈変娇鐢ㄨ瀵嗛挜鐨勫鎴风鍜屽簲鐢ㄧ▼搴?/li>
              <li>姝ゆ搷浣滀笉鍙€嗭紝璇风‘淇濆凡澶囦唤閲嶈閰嶇疆淇℃伅</li>
            </ul>
          </div>

          <div class="confirm-section">
            <p class="confirm-text">涓轰簡纭鎮ㄤ簡瑙ｆ搷浣滈闄╋紝璇疯緭鍏ュ簲鐢↖D锛?/p>
            <div class="confirm-input">
              <span class="confirm-code">{{ application.appId }}</span>
              <a-input
                v-model="checkInfo"
                placeholder="璇疯緭鍏ヤ笂鏂瑰簲鐢↖D杩涜纭"
                @paste.native.capture.prevent="handlePaste"
                style="margin-top: 12px"
                size="large"
              />
            </div>
          </div>
        </div>
      </a-modal>

      <!-- SDK閰嶇疆绀轰緥寮圭獥 -->
      <a-modal
        :visible="sdkModalVisible"
        title="SDK閰嶇疆绀轰緥"
        :width="800"
        @cancel="closeSdkModal"
        :footer="null"
        :destroyOnClose="true"
      >
        <div class="sdk-config-content">
          <div class="config-block">
            <div class="config-title">Maven渚濊禆</div>
            <pre class="config-code"><code>&lt;dependency&gt;
    &lt;groupId&gt;cc.liexiot&lt;/groupId&gt;
    &lt;artifactId&gt;liexiot-openapi-sdk&lt;/artifactId&gt;
    &lt;version&gt;1.0.0&lt;/version&gt;
&lt;/dependency&gt;</code></pre>
          </div>
          <div class="config-block">
            <div class="config-title">Spring Boot閰嶇疆</div>
            <div class="config-hint">閰嶇疆鏂囦欢浣嶇疆锛歝lasspath:resources/config/liexiot.properties</div>
            <pre class="config-code"><code># 鍗忚閰嶇疆锛堥粯璁TTP锛岀敓浜х幆澧冨缓璁惎鐢℉TTPS锛?iot.sdk.enable.https=false

# 鏈嶅姟鍣ㄥ湴鍧€锛堜笉鍖呭惈鍗忚鍓嶇紑http/https锛?universal.iot.host={{ getServerHost() }}

# OAuth2瀹㈡埛绔嚟璇?universal.iot.clientId={{ application.appId }}
universal.iot.clientSecret={{ showAppSecret ? application.appSecret : '璇峰厛鍦ㄥ簲鐢ㄤ俊鎭腑鏄剧ず瀵嗛挜' }}

# 鎺堟潈妯″紡閰嶇疆
# password: 瀵嗙爜妯″紡锛岄渶瑕佹彁渚涚敤鎴峰悕瀵嗙爜
# client_credentials: 瀹㈡埛绔ā寮忥紝浠呬娇鐢╟lientId鍜宑lientSecret锛堟帹鑽愶級
universal.iot.grantType=client_credentials

# 瀵嗙爜妯″紡涓撶敤閰嶇疆锛堜粎褰揼rantType=password鏃堕渶瑕侊級
# universal.iot.username=your-username
# universal.iot.password=your-password</code></pre>
          </div>
          <div class="sdk-tips">
            <a-icon type="info-circle" style="color: #1890ff; margin-right: 6px;" />
            <span>鎺ㄨ崘浣跨敤 <strong>client_credentials</strong> 妯″紡锛屾洿瀹夊叏渚挎嵎銆傝缁嗙敤娉曡鏌ョ湅 
              <a href="https://docs.liexiot.cc/iot/http/java-sdk.html" target="_blank" style="color: #1890ff;">瀹樻柟鏂囨。</a>
            </span>
            <a-button type="link" size="small" @click="copySdkConfig" style="margin-left: 12px;">
              <a-icon type="copy" /> 澶嶅埗閰嶇疆
            </a-button>
          </div>
        </div>
      </a-modal>

      <!-- 琛ㄥ崟缁勪欢 -->
      <create-form
        ref="createForm"
        :statusOptions="statusOptions"
        :deleteOptions="[]"
        @ok="getList"
      />
    </a-card>
  </div>
</template>

<script>
import DeviceBind from '@/views/application/modules/DeviceBind'
import {enable, enableOrDisablePush, getApplication, resetSecret} from '@/api/application/application'
import CreateForm from '@/views/application/modules/CreateForm'
import HttpPushConfig from '@/views/application/modules/HttpPushConfig'
import RocketMQPushConfig from '@/views/application/modules/RocketMQPushConfig'
import MQTTPushConfig from '@/views/application/modules/MQTTPushConfig'
import JDBCPushConfig from '@/views/application/modules/JDBCPushConfig'

export default {
  name: 'ApplicationDetail',
  components: {
    DeviceBind,
    CreateForm,
    HttpPushConfig,
    RocketMQPushConfig,
    MQTTPushConfig,
    JDBCPushConfig
  },
  data() {
    return {
      unionId: null,
      appUniqueId: null,
      application: {},
      loading: false,
      statusOptions: [],
      activeKey: '1',
      showAppSecret: false,
      sdkModalVisible: false,
      checkInfo: undefined,
      modalVisible: false,
      httpEnable: false,
      openEnable: false,
      httpConfig: null
    }
  },
  created() {
    this.appUniqueId = this.$route.params.appUniqueId
    this.getList()
  },
  methods: {
    /** 鑾峰彇搴旂敤璇︽儏 */
    getList() {
      this.loading = true
      getApplication(this.appUniqueId).then(response => {
        this.application = response.data
        this.unionId = response.data.unionId
        this.httpEnable = response.data.httpEnable

        // 瑙ｆ瀽閰嶇疆JSON
        try {
          this.httpConfig = response.data.cfg ? JSON.parse(response.data.cfg) : null
        } catch (error) {
          console.error('瑙ｆ瀽閰嶇疆JSON澶辫触:', error)
          this.httpConfig = null
        }

        this.loading = false
      }).catch(() => {
        this.$message.error('鑾峰彇搴旂敤淇℃伅澶辫触')
        this.back()
      })

      this.getDicts('sys_normal_disable').then(response => {
        this.statusOptions = response.data
      })
    },

    /** 鍒囨崲鏍囩椤?*/
    switchTab(key) {
      this.activeKey = key
    },

    /** 鏍煎紡鍖栨棩鏈熸椂闂?*/
    formatDateTime(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },

    /** 鏄剧ず/闅愯棌瀵嗛挜 */
    appSecretShow() {
      this.showAppSecret = !this.showAppSecret
    },

    /** 鑾峰彇HTTP閰嶇疆 */
    getHttpConfig() {
      if (!this.httpConfig) return null
      return this.httpConfig.http || null
    },

    /** 鑾峰彇RocketMQ閰嶇疆 */
    getRocketMQConfig() {
      if (!this.httpConfig || !this.httpConfig.rocketMQ) return {}
      return this.httpConfig.rocketMQ
    },

    /** 鑾峰彇MQTT閰嶇疆 */
    getMQTTConfig() {
      if (!this.httpConfig || !this.httpConfig.mqtt) return {}
      return this.httpConfig.mqtt
    },

    /** 鑾峰彇JDBC閰嶇疆 */
    getJDBCConfig() {
      if (!this.httpConfig || !this.httpConfig.jdbc) return {}
      return this.httpConfig.jdbc
    },

    /** 妫€鏌ユ槸鍚︽湁浠讳綍閰嶇疆 */
    hasAnyConfig() {
      return (this.httpConfig && this.httpConfig.http && (this.httpConfig.http.url || this.httpConfig.http.secret)) ||
        (this.httpConfig && this.httpConfig.rocketMQ && Object.keys(this.httpConfig.rocketMQ).length > 0) ||
        (this.httpConfig && this.httpConfig.mqtt && Object.keys(this.httpConfig.mqtt).length > 0) ||
        (this.httpConfig && this.httpConfig.jdbc && Object.keys(this.httpConfig.jdbc).length > 0)
    },

    /** 鑾峰彇閰嶇疆 */
    getConfig(type) {
      if (!this.httpConfig || !this.httpConfig[type]) {
        const defaultSupport = {
          'http': true,
          'rocketmq': false,
          'kafka': false,
          'mqtt': true,
          'jdbc': false
        }
        return {
          support: defaultSupport[type] || false,
          enable: false
        }
      }

      const config = this.httpConfig[type]
      if (config.support === undefined) {
        const defaultSupport = {
          'http': true,
          'rocketmq': false,
          'kafka': false,
          'mqtt': true,
          'jdbc': false
        }
        config.support = defaultSupport[type] || false
      }

      if (config.enable === undefined) {
        if (type === 'http') {
          config.enable = !!(config.url || config.secret)
        } else if (type === 'rocketmq') {
          config.enable = !!(config.namesrvAddr || config.topic)
        } else if (type === 'kafka') {
          config.enable = !!(config.bootstrapServers || config.topic)
        } else if (type === 'mqtt') {
          config.enable = !!(config.url || config.topic)
        } else if (type === 'jdbc') {
          config.enable = !!(config.url || config.username)
        } else {
          config.enable = false
        }
      }

      return config
    },

    onHttpEnableChange(checked) {
      // 鍚敤鍓嶆鏌ユ槸鍚︽湁閰嶇疆
      if (checked && !this.hasHttpConfig()) {
        this.$message.warning('璇峰厛閰嶇疆 HTTP 鎺ㄩ€佸湴鍧€鍜屽瘑閽?)
        // 寮曞鐢ㄦ埛鍘婚厤缃?        this.$refs.createForm.handleDevelopUpdate(undefined, this.application.appUniqueId, this.application.appId, this.unionId)
        return
      }
      this.enableOrDisablePushConfig('http', checked)
    },
    onMqttEnableChange(checked) {
      // MQTT鏄郴缁熷唴缃紝鐐瑰嚮鍚敤浼氳嚜鍔ㄩ厤缃紝涓嶉渶瑕佹牎楠?      this.enableOrDisablePushConfig('mqtt', checked)
    },
    onRocketMQEnableChange(checked) {
      this.enableOrDisablePushConfig('rocketmq', checked)
    },
    onJDBCEnableChange(checked) {
      this.enableOrDisablePushConfig('jdbc', checked)
    },

    /** 鍚敤/鍋滅敤鎺ㄩ€侀厤缃?*/
    enableOrDisablePushConfig(pushType, enable) {
      if (this.httpConfig && this.httpConfig[pushType]) {
        this.httpConfig[pushType].enable = enable
      }
      enableOrDisablePush(this.appUniqueId, pushType, enable)
        .then(response => {
          if (response.code === 0) {
            this.$message.success(enable ? `${this.getPushTypeName(pushType)}鎺ㄩ€佸凡鍚敤` : `${this.getPushTypeName(pushType)}鎺ㄩ€佸凡鍋滅敤`)
            this.refreshPushConfig()
          } else {
            if (this.httpConfig && this.httpConfig[pushType]) {
              this.httpConfig[pushType].enable = !enable
            }
            this.$message.error(response.msg || '鎿嶄綔澶辫触')
          }
        })
        .catch(error => {
          if (this.httpConfig && this.httpConfig[pushType]) {
            this.httpConfig[pushType].enable = !enable
          }
          this.$message.error('缃戠粶閿欒锛屾搷浣滃け璐?)
          console.error('鍚敤/鍋滅敤鎺ㄩ€侀厤缃け璐?', error)
        })
    },

    /** 鑾峰彇鎺ㄩ€佹柟寮忕殑涓枃鍚嶇О */
    getPushTypeName(pushType) {
      const typeNames = {
        'http': 'HTTP',
        'rocketmq': 'RocketMQ',
        'mqtt': 'MQTT',
        'jdbc': 'JDBC'
      }
      return typeNames[pushType] || pushType
    },

    /** 鍒锋柊鎺ㄩ€侀厤缃俊鎭?*/
    refreshPushConfig() {
      this.loading = true
      getApplication(this.appUniqueId).then(response => {
        this.application = response.data
        try {
          const newHttpConfig = response.data.cfg ? JSON.parse(response.data.cfg) : null
          if (newHttpConfig) {
            this.httpConfig = {...this.httpConfig, ...newHttpConfig}
            Object.keys(newHttpConfig).forEach(key => {
              if (this.httpConfig[key] && typeof newHttpConfig[key] === 'object') {
                this.httpConfig[key] = {...this.httpConfig[key], ...newHttpConfig[key]}
              }
            })
          }
        } catch (error) {
          console.error('瑙ｆ瀽閰嶇疆JSON澶辫触:', error)
        }
        this.loading = false
      }).catch(error => {
        console.error('鍒锋柊鎺ㄩ€侀厤缃け璐?', error)
        this.$message.warning('閰嶇疆鍒锋柊澶辫触锛屼絾鏈湴鐘舵€佸凡鏇存柊')
        this.loading = false
      })
    },

    /** 杩斿洖涓婁竴绾?*/
    back() {
      this.$router.push({name: 'Application'})
    },

    /** 鏄剧ず閲嶇疆瀵嗛挜寮圭獥 */
    showModal() {
      this.modalVisible = true
      this.checkInfo = undefined
    },

    /** 鍙栨秷閲嶇疆瀵嗛挜 */
    modalCancel() {
      this.modalVisible = false
      this.checkInfo = undefined
    },

    /** 绂佹绮樿创 */
    handlePaste() {
      this.$message.warning('涓虹‘淇濇搷浣滃畨鍏紝璇锋墜鍔ㄨ緭鍏ュ簲鐢↖D')
    },

    /** 閲嶇疆瀵嗛挜 */
    handleReset(row) {
      if (this.checkInfo !== this.application.appId) {
        this.$message.error('杈撳叆鐨勫簲鐢↖D涓嶆纭?)
        return
      }

      resetSecret({appUniqueId: row.appUniqueId}).then(() => {
        this.getList()
        this.$message.success('瀵嗛挜閲嶇疆鎴愬姛')
        this.modalCancel()
      }).catch(() => {
        this.$message.error('瀵嗛挜閲嶇疆澶辫触')
      })
    },

    /** 澶嶅埗鍒板壀璐存澘 */
    copyToClipboard(text) {
      if (navigator.clipboard) {
        navigator.clipboard.writeText(text).then(() => {
          this.$message.success('宸插鍒跺埌鍓创鏉?)
        }).catch(() => {
          this.fallbackCopyTextToClipboard(text)
        })
      } else {
        this.fallbackCopyTextToClipboard(text)
      }
    },
    fallbackCopyTextToClipboard(text) {
      const textArea = document.createElement('textarea')
      textArea.value = text
      document.body.appendChild(textArea)
      textArea.focus()
      textArea.select()
      try {
        document.execCommand('copy')
        this.$message.success('宸插鍒跺埌鍓创鏉?)
      } catch (err) {
        this.$message.error('澶嶅埗澶辫触')
      }
      document.body.removeChild(textArea)
    },

    /** 鎵撳紑SDK寮圭獥 */
    openSdkModal() {
      this.sdkModalVisible = true
    },
    /** 鍏抽棴SDK寮圭獥 */
    closeSdkModal() {
      this.sdkModalVisible = false
    },

    /** 澶嶅埗SDK閰嶇疆 */
    copySdkConfig() {
      const config = `# Maven渚濊禆
<dependency>
    <groupId>cc.liexiot</groupId>
    <artifactId>liexiot-openapi-sdk</artifactId>
    <version>1.0.0</version>
</dependency>

# Spring Boot閰嶇疆
# 鍗忚閰嶇疆锛堥粯璁TTP锛岀敓浜х幆澧冨缓璁惎鐢℉TTPS锛?iot.sdk.enable.https=false

# 鏈嶅姟鍣ㄥ湴鍧€锛堜笉鍖呭惈鍗忚鍓嶇紑http/https锛?universal.iot.host=${this.getServerHost()}

# OAuth2瀹㈡埛绔嚟璇?universal.iot.clientId=${this.application.appId}
universal.iot.clientSecret=${this.showAppSecret ? this.application.appSecret : '璇峰厛鏄剧ず瀵嗛挜'}

# 鎺堟潈妯″紡閰嶇疆
# password: 瀵嗙爜妯″紡锛岄渶瑕佹彁渚涚敤鎴峰悕瀵嗙爜
# client_credentials: 瀹㈡埛绔ā寮忥紝浠呬娇鐢╟lientId鍜宑lientSecret锛堟帹鑽愶級
universal.iot.grantType=client_credentials

# 瀵嗙爜妯″紡涓撶敤閰嶇疆锛堜粎褰揼rantType=password鏃堕渶瑕侊級
# universal.iot.username=your-username
# universal.iot.password=your-password`
      this.copyToClipboard(config)
    },

    /** 鑾峰彇鏈嶅姟鍣ㄥ湴鍧€ */
    getServerHost() {
      return window.location.host
    },

    /** 妫€鏌ユ槸鍚︽湁HTTP閰嶇疆 */
    hasHttpConfig() {
      const httpConfig = this.getHttpConfig()
      return httpConfig && httpConfig.url && httpConfig.appSecret
    },

    /** 妫€鏌ユ槸鍚︽湁MQTT閰嶇疆 */
    hasMQTTConfig() {
      const mqttConfig = this.getMQTTConfig()
      return mqttConfig && mqttConfig.server && mqttConfig.port
    }
  }
}
</script>

<style lang="less" scoped>
/* 椤甸潰瀹瑰櫒鏍峰紡 */
.app-container {
  background: #ffffff;
}

.ant-card {
  background: #ffffff;
  border: none;
  box-shadow: none;
}

/* 椤甸潰澶撮儴鏍峰紡 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #ffffff;
  border-bottom: 1px solid #e8eaed;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  color: #64748b;

  &:hover {
    background: #e2e8f0;
    border-color: #1966ff;
    color: #1966ff;
    transform: scale(1.05);
  }
}

.page-title h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #262626;
  line-height: 1.2;
}

/* 鑷畾涔夋爣绛鹃〉鏍峰紡 */
.custom-tabs-container {
  background: #fff;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
  overflow: hidden;
}

.custom-tabs-nav {
  display: flex;
  background: #fafafa;
  border-bottom: 1px solid #e8e8e8;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.custom-tabs-nav::-webkit-scrollbar {
  display: none;
}

.custom-tab-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #666;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  min-width: fit-content;
  border-right: 1px solid #e8e8e8;
  background: #fafafa;
}

.custom-tab-item:last-child {
  border-right: none;
}

.custom-tab-item:hover {
  background: #e6f7ff;
  color: #1890ff;
}

.custom-tab-item.active {
  background: #ffffff;
  color: #1890ff;
  border-bottom: 2px solid #1890ff;
  margin-bottom: -1px;
}

.custom-tab-content {
  min-height: 500px;
  background: #fff;
}

.tab-pane {
  padding: 10px;
}

/* 璁惧淇℃伅椤甸潰鏍峰紡 */
.device-basic-info {
  background: #ffffff;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 16px;
}

.basic-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e8e8e8;
}

.basic-info-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #262626;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.basic-info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.compact-grid {
  grid-template-columns: repeat(2, 1fr);
  gap: 16px 24px;
}

.three-columns {
  grid-template-columns: repeat(3, 1fr);
  gap: 16px 24px;
}

.info-description {
  display: flex;
  align-items: flex-start;
  padding: 12px 0;
  margin-top: 8px;
  border-top: 1px solid #f0f0f0;
  
  .info-label {
    min-width: 90px;
    width: 90px;
  }
  
  .info-value {
    flex: 1;
    line-height: 1.6;
  }
}

.info-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.info-item-full {
  grid-column: 1 / -1;
}

.info-label {
  min-width: 90px;
  width: 90px;
  font-size: 13px;
  color: #8c8c8c;
  margin-right: 12px;
  flex-shrink: 0;
  text-align: left;
}

.info-value-group {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.info-value {
  font-size: 13px;
  color: #262626;
  line-height: 1.4;
  
  &.code {
    font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
    color: #1890ff;
  }
}

.copy-action-btn {
  width: 18px;
  height: 18px;
  border-radius: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8c8c8c;
  background: transparent;
  border: none;
  transition: all 0.2s ease;
  font-size: 10px;
  margin-left: 2px;
  flex-shrink: 0;
}

.copy-action-btn:hover {
  color: #1890ff;
  background: #f0f8ff;
}

/* 寮€鍙戜俊鎭壒娈婂竷灞€ */
.dev-info-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dev-info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dev-info-label {
  font-size: 13px;
  color: #8c8c8c;
  font-weight: 500;
}

.dev-info-value {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: #f5f6fa;
  border-radius: 6px;
  border: 1px solid #e8eaed;
  
  .code-text {
    flex: 1;
    font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
    font-size: 13px;
    color: #1890ff;
    word-break: break-all;
  }
}

/* SDK閰嶇疆鍖哄煙 */
.sdk-config-section {
  margin-top: 24px;
  padding: 16px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.sdk-config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.sdk-config-title {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-weight: 600;
  color: #262626;
}

.sdk-config-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.config-block {
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #e8e8e8;
  
  .config-title {
    padding: 8px 12px;
    background: #f5f6fa;
    border-bottom: 1px solid #e8e8e8;
    font-size: 13px;
    font-weight: 600;
    color: #595959;
  }
}

.config-hint {
  margin: 6px 12px 8px;
  font-size: 12px;
  color: #8c8c8c;
}

.config-code {
  margin: 0;
  padding: 12px;
  background: #fff;
  
  code {
    font-family: 'Monaco', 'Menlo', 'Consolas', monospace;
    font-size: 12px;
    line-height: 1.6;
    color: #262626;
    display: block;
    white-space: pre-wrap;
    word-break: break-all;
  }
}

.sdk-tips {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  background: #e6f7ff;
  border-radius: 6px;
  border: 1px solid #91d5ff;
  font-size: 13px;
  line-height: 1.6;
  color: #595959;
  
  strong {
    color: #1890ff;
    font-weight: 600;
  }
  
  a {
    text-decoration: none;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

/* 鎺ㄩ€侀厤缃尯鍩?*/
.push-config-section {
  margin-bottom: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.config-title {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-weight: 600;
  color: #262626;
}

.config-empty-tip {
  display: flex;
  align-items: center;
  padding: 12px;
  margin-top: 12px;
  background: #fffbe6;
  border-radius: 6px;
  border: 1px solid #ffe58f;
  font-size: 13px;
  color: #8c8c8c;
}

.empty-tip {
  text-align: center;
  padding: 40px;
  color: #8c8c8c;
}

/* 閲嶇疆瀵嗛挜纭寮圭獥鏍峰紡 */
.reset-confirm {
  .warning-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .warning-icon {
      color: #faad14;
      font-size: 24px;
      margin-right: 12px;
    }

    .warning-title {
      font-size: 18px;
      font-weight: 600;
      color: #d48806;
      margin: 0;
    }
  }

  .risk-warning {
    background: #fff7e6;
    border: 1px solid #ffd591;
    border-radius: 8px;
    padding: 16px;
    margin-bottom: 20px;

    .risk-title {
      display: flex;
      align-items: center;
      margin-bottom: 12px;
      font-weight: 600;
      color: #d48806;

      .risk-icon {
        color: #fa8c16;
        margin-right: 8px;
      }
    }

    .risk-list {
      margin: 0;
      padding-left: 20px;

      li {
        color: #8c8c8c;
        line-height: 1.6;
        margin-bottom: 8px;
        font-size: 14px;

        &:last-child {
          margin-bottom: 0;
        }
      }
    }
  }

  .confirm-section {
    .confirm-text {
      font-size: 14px;
      color: #595959;
      margin-bottom: 16px;
      font-weight: 500;
    }

    .confirm-input {
      .confirm-code {
        display: block;
        background: #f5f5f5;
        padding: 8px 12px;
        border-radius: 6px;
        font-size: 14px;
        font-family: 'Monaco', 'Menlo', monospace;
        color: #1890ff;
        text-align: center;
        margin-bottom: 8px;
        border: 1px solid #d9d9d9;
      }
    }
  }
}
</style>

