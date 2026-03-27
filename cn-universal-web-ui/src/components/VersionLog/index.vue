<template>
  <div>
    <!-- 涓棿寮圭獥妯″紡 -->
    <a-modal
      v-model="modalVisible"
      :title="null"
      :footer="null"
      :width="600"
      :centered="true"
      :maskClosable="false"
      :closable="true"
      wrapClassName="version-modal-wrapper"
      @cancel="handleModalClose"
    >
      <div class="version-modal-content">
        <div class="version-modal-header">
          <div class="header-icon">
            <a-icon type="rocket" theme="twoTone" :style="{ fontSize: '48px' }" />
          </div>
          <h2 class="header-title">{{ $t('version.new.release') || '馃帀 鏂扮増鏈彂甯? }}</h2>
          <div class="header-version">
            <a-tag color="blue" style="font-size: 16px; padding: 4px 16px;">{{ currentVersion }}</a-tag>
          </div>
        </div>
        
        <a-spin :spinning="loading">
          <!-- 璋冭瘯淇℃伅 -->
          <div v-if="loading" style="text-align: center; padding: 40px;">
            <a-icon type="loading" />
            <span style="margin-left: 8px;">鍔犺浇鐗堟湰淇℃伅涓?..</span>
          </div>
          
          <!-- 鍏憡淇℃伅锛堜紭鍏堟樉绀猴紝闇€瑕佸紑鍚紑鍏筹級-->
          <div v-if="!loading && announcement && announcement.enabled !== false" class="announcement-section">
            <div class="announcement-content">
              <div class="announcement-header">
                <h3>{{ announcement.title }}</h3>
              </div>
              <p class="announcement-text">{{ announcement.content }}</p>
              
              <!-- 鎶曠エ鎸夐挳锛堥啋鐩級-->
              <div class="announcement-actions">
                <a-button 
                  type="primary" 
                  size="large" 
                  icon="like"
                  @click="openVoteLink" 
                  block
                  class="vote-button"
                >
                  {{ announcement.voteText }}
                </a-button>
                
                <!-- 椤圭洰鍦板潃鎸夐挳 -->
                <a-button 
                  type="default" 
                  size="large" 
                  icon="github"
                  @click="openProjectLink" 
                  block
                  class="project-button"
                >
                  {{ announcement.projectText }}
                </a-button>
              </div>
              
              <!-- 閲嶈鎻愮ず -->
              <div v-if="announcement.notice" class="announcement-notice">
                <a-alert :message="announcement.notice" type="info" show-icon />
              </div>
            </div>
            
            <!-- 鍒嗛殧绾?-->
            <a-divider v-if="latestVersion">鐗堟湰鏇存柊淇℃伅</a-divider>
          </div>
          
          <!-- 鏈€鏂扮増鏈俊鎭?-->
          <div v-if="!loading && latestVersion" class="latest-version-content">
            <div class="version-info-section">
              <div class="version-meta">
                <span class="version-number">{{ latestVersion.version }}</span>
                <span class="version-date">{{ latestVersion.date }}</span>
                <a-tag :color="getVersionColor(latestVersion.type)">{{ getVersionTypeLabel(latestVersion.type) }}</a-tag>
              </div>
              
              <h3 class="version-title">{{ latestVersion.title }}</h3>
              <p class="version-description">{{ latestVersion.description }}</p>
              
              <div v-if="latestVersion.features && latestVersion.features.length" class="version-features">
                <h4>鉁?涓昏鏇存柊</h4>
                <ul>
                  <li v-for="feature in latestVersion.features" :key="feature">{{ feature }}</li>
                </ul>
              </div>
            </div>
            
            <div class="version-actions">
              <a-button type="primary" size="large" @click="markAsReadAndClose" block>
                {{ $t('version.i.know') || '鎴戠煡閬撲簡' }}
              </a-button>
              <a-button type="link" size="large" @click="viewChangelog(latestVersion)" v-if="latestVersion.changelog" block>
                {{ $t('version.view.changelog') || '鏌ョ湅瀹屾暣鏇存柊鏃ュ織' }}
              </a-button>
            </div>
          </div>
        </a-spin>
      </div>
    </a-modal>
    
    <!-- 鍙充笂瑙掑浘鏍囪Е鍙戝櫒锛堜繚鐣欐墜鍔ㄦ煡鐪嬪姛鑳斤級 -->
    <span @click="openModal" class="version-trigger" ref="versionRef">
      <a-icon style="font-size: 20px;" type="rocket" />
      <a-badge :count="newVersionCount" :offset="[10, 0]" v-if="newVersionCount > 0" />
    </span>
  </div>
</template>

<script>
import versionService from '@/services/versionService'

export default {
  name: 'VersionLog',
  data() {
    return {
      modalVisible: false,
      loading: false,
      currentVersion: '',
      newVersionCount: 0,
      versionList: [],
      latestVersion: null,
      changelogUrl: '',
      hasShownModal: false, // 鏍囪褰撳墠浼氳瘽鏄惁宸叉樉绀鸿繃寮圭獥
      announcement: null // 鍏憡淇℃伅
    }
  },
  async mounted() {
    // 寤惰繜鍔犺浇骞惰嚜鍔ㄦ樉绀哄脊绐?    setTimeout(async () => {
      await this.loadVersionData()
      // 妫€鏌ユ槸鍚﹂渶瑕佽嚜鍔ㄥ脊鍑?      this.$nextTick(() => {
        this.checkAndShowModal()
      })
    }, 1000)
  },
  created() {
    // 纭繚鐗堟湰鏈嶅姟姝ｇ‘鍒濆鍖?    console.log('VersionLog 缁勪欢宸插垱寤?)
    console.log('versionService:', versionService)
  },
  methods: {
    openModal() {
      // 鎵嬪姩鎵撳紑寮圭獥
      this.modalVisible = true
      this.loadVersionData()
    },
    handleModalClose() {
      // 鍏抽棴寮圭獥鏃舵爣璁颁负宸叉樉绀?      this.modalVisible = false
      this.hasShownModal = true
    },
    checkAndShowModal() {
      // 妫€鏌ユ槸鍚﹂渶瑕佽嚜鍔ㄦ樉绀哄脊绐?      console.log('=== checkAndShowModal 寮€濮嬫鏌?===')
      console.log('hasShownModal:', this.hasShownModal)
      console.log('announcement:', this.announcement)
      console.log('latestVersion:', this.latestVersion)
      console.log('newVersionCount:', this.newVersionCount)
      
      if (this.hasShownModal) {
        console.log('褰撳墠浼氳瘽宸叉樉绀鸿繃寮圭獥锛岃烦杩?)
        return
      }
      
      // 浼樺厛妫€鏌ュ叕鍛婏紙鍏憡寮€鍚笖璁剧疆涓烘瘡娆￠兘鏄剧ず锛?      if (this.announcement && this.announcement.enabled !== false && this.announcement.showOnce === false) {
        // 妫€鏌ヤ粖澶╂槸鍚﹀凡缁忔樉绀鸿繃
        const today = new Date().toDateString() // 鏍煎紡: "Mon Oct 30 2025"
        const lastShownDate = localStorage.getItem('announcement_last_shown_date')
        
        if (lastShownDate === today) {
          console.log('浠婂ぉ宸叉樉绀鸿繃鍏憡锛岃烦杩?)
          return
        }
        
        console.log('妫€娴嬪埌鍏憡锛堝凡寮€鍚紝姣忔鏄剧ず锛夛紝鑷姩鏄剧ず寮圭獥')
        this.modalVisible = true
        this.hasShownModal = true
        // 璁板綍浠婂ぉ宸叉樉绀?        localStorage.setItem('announcement_last_shown_date', today)
        return
      }
      
      if (!this.latestVersion) {
        console.log('娌℃湁鏈€鏂扮増鏈暟鎹紝璺宠繃')
        return
      }
      
      // 妫€鏌ユ渶鏂扮増鏈殑 isNew 鏍囪
      if (!this.latestVersion.isNew) {
        console.log('鏈€鏂扮増鏈笉鏄柊鐗堟湰锛岃烦杩?)
        return
      }
      
      // 妫€鏌ユ渶鏂扮増鏈槸鍚﹀凡璇?      const isRead = versionService.isVersionRead(this.latestVersion.version)
      console.log(`鐗堟湰 ${this.latestVersion.version} 鏄惁宸茶:`, isRead)
      
      if (!isRead) {
        console.log('妫€娴嬪埌鏂扮増鏈紝鑷姩鏄剧ず寮圭獥:', this.latestVersion.version)
        this.modalVisible = true
        this.hasShownModal = true
      } else {
        console.log('鏈€鏂扮増鏈凡璇伙紝涓嶆樉绀哄脊绐?)
      }
    },
    async loadVersionData() {
      try {
        this.loading = true
        console.log('寮€濮嬪姞杞界増鏈暟鎹?..')
        
        const versionInfo = await versionService.getVersionInfo()
        console.log('鐗堟湰鏁版嵁鍔犺浇鎴愬姛:', versionInfo)
        
        this.currentVersion = versionInfo.currentVersion || '1.0.0'
        this.versionList = versionInfo.versions || []
        this.changelogUrl = versionInfo.changelogUrl || 'https://gitee.com/LiexIoT/Universal-IoT-Java/releases'
        this.announcement = versionInfo.announcement || null // 鍔犺浇鍏憡
        
        console.log('鍏憡淇℃伅:', this.announcement)
        
        // 鑾峰彇鏈€鏂扮増鏈紙绗竴涓増鏈級
        if (this.versionList.length > 0) {
          this.latestVersion = this.versionList[0]
        }
        
        console.log('褰撳墠鐗堟湰:', this.currentVersion)
        console.log('鏈€鏂扮増鏈?', this.latestVersion)
        console.log('鐗堟湰鍒楄〃:', this.versionList)
        console.log('鐗堟湰鏁伴噺:', this.versionList.length)
        
        // 寤惰繜鏇存柊鏂扮増鏈鏁帮紝纭繚鏁版嵁鍔犺浇瀹屾垚
        this.$nextTick(() => {
          this.newVersionCount = versionService.getNewVersionCount()
          console.log('鏂扮増鏈暟閲?', this.newVersionCount)
        })
      } catch (error) {
        console.error('Failed to load version data:', error)
        this.$message.error('鍔犺浇鐗堟湰淇℃伅澶辫触')
        
        // 濡傛灉鍔犺浇澶辫触锛屼娇鐢ㄩ粯璁ゆ暟鎹?        this.currentVersion = '1.0.0'
        this.versionList = []
        this.latestVersion = null
        this.announcement = null
        this.changelogUrl = 'https://gitee.com/LiexIoT/Universal-IoT-Java/releases'
      } finally {
        this.loading = false
      }
    },
    getVersionColor(type) {
      return versionService.getVersionTypeColor(type)
    },
    getVersionTypeLabel(type) {
      return versionService.getVersionTypeLabel(type, this.$i18n.locale)
    },
    markAsReadAndClose() {
      // 鏍囪鏈€鏂扮増鏈负宸茶骞跺叧闂脊绐?      if (this.latestVersion) {
        versionService.markAsRead(this.latestVersion.version)
        this.updateNewVersionCount()
        this.$message.success(`${this.$t('version.marked.read') || '宸叉爣璁颁负宸茶'}: ${this.latestVersion.version}`)
      }
      this.modalVisible = false
    },
    markAsReadAndView(item) {
      // 鏍囪涓哄凡璇诲苟鏌ョ湅璇︽儏
      versionService.markAsRead(item.version)
      this.updateNewVersionCount()
      this.$message.success(`${this.$t('version.marked.read')}: ${item.version}`)
    },
    viewDetails(item) {
      // 鏌ョ湅鐗堟湰璇︽儏
      this.$message.info(`${this.$t('version.view.details')}: ${item.version}`)
      // 鏍囪涓哄凡璇?      versionService.markAsRead(item.version)
      // 鏇存柊鏂扮増鏈鏁?      this.updateNewVersionCount()
    },
    viewChangelog(item) {
      // 鎵撳紑澶栭儴鏇存柊鏃ュ織
      if (item.changelog) {
        window.open(item.changelog, '_blank')
        // 鏍囪涓哄凡璇?        versionService.markAsRead(item.version)
        this.updateNewVersionCount()
      } else {
        this.$message.warning('璇ョ増鏈殏鏃犳洿鏂版棩蹇?)
      }
    },
    viewAllVersions() {
      // 鎵撳紑鎵€鏈夌増鏈〉闈?      window.open(this.changelogUrl, '_blank')
    },
    updateNewVersionCount() {
      // 鏇存柊鏂扮増鏈鏁?      this.newVersionCount = versionService.getNewVersionCount()
    },
    openVoteLink() {
      // 鎵撳紑鎶曠エ閾炬帴
      if (this.announcement && this.announcement.voteLink) {
        window.open(this.announcement.voteLink, '_blank')
        this.$message.success('鎰熻阿鎮ㄧ殑鏀寔锛?)
      }
    },
    openProjectLink() {
      // 鎵撳紑椤圭洰閾炬帴
      if (this.announcement && this.announcement.projectLink) {
        window.open(this.announcement.projectLink, '_blank')
      }
    }
  }
}
</script>

<style lang="less" scoped>
.version-trigger {
  display: inline-block;
  transition: all 0.3s;
  cursor: pointer;
  position: relative;
  
  span {
    vertical-align: initial;
  }
  
  &:hover {
    transform: scale(1.1);
  }
}

.version-modal-content {
  .version-modal-header {
    text-align: center;
    padding: 20px 0 24px;
    border-bottom: 1px solid #f0f0f0;
    
    .header-icon {
      margin-bottom: 16px;
      animation: bounce 2s infinite;
    }
    
    .header-title {
      font-size: 24px;
      font-weight: 600;
      margin: 12px 0;
      color: #1890ff;
    }
    
    .header-version {
      margin-top: 12px;
    }
  }
  
  .latest-version-content {
    padding: 24px 0;
    
    .announcement-section {
      margin-bottom: 24px;
      
      .announcement-content {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 12px;
        padding: 24px;
        color: white;
        margin-bottom: 16px;
        
        .announcement-header {
          text-align: center;
          margin-bottom: 16px;
          
          h3 {
            font-size: 20px;
            font-weight: 600;
            color: white;
            margin: 0;
            text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
          }
        }
        
        .announcement-text {
          font-size: 15px;
          line-height: 1.8;
          color: rgba(255, 255, 255, 0.95);
          text-align: center;
          margin-bottom: 20px;
        }
        
        .announcement-actions {
          display: flex;
          flex-direction: column;
          gap: 12px;
          margin-bottom: 16px;
          
          .vote-button {
            height: 50px;
            font-size: 16px;
            font-weight: 600;
            background: #ff4d4f;
            border-color: #ff4d4f;
            box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4);
            animation: pulse 2s infinite;
            
            &:hover {
              background: #ff7875;
              border-color: #ff7875;
              transform: translateY(-2px);
              box-shadow: 0 6px 16px rgba(255, 77, 79, 0.5);
            }
          }
          
          .project-button {
            height: 44px;
            font-size: 15px;
            background: white;
            color: #667eea;
            border: 2px solid white;
            
            &:hover {
              background: rgba(255, 255, 255, 0.9);
              color: #764ba2;
              transform: translateY(-2px);
            }
          }
        }
        
        .announcement-notice {
          margin-top: 16px;
          
          /deep/ .ant-alert {
            background: rgba(255, 255, 255, 0.15);
            border: 1px solid rgba(255, 255, 255, 0.3);
            
            .ant-alert-message {
              color: white;
              font-weight: 500;
            }
            
            .ant-alert-icon {
              color: white;
            }
          }
        }
      }
    }
    
    .version-info-section {
      margin-bottom: 24px;
      
      .version-meta {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 16px;
        
        .version-number {
          font-size: 18px;
          font-weight: 600;
          color: #1890ff;
        }
        
        .version-date {
          font-size: 14px;
          color: #999;
        }
      }
      
      .version-title {
        font-size: 18px;
        font-weight: 600;
        margin: 12px 0;
        color: #333;
      }
      
      .version-description {
        font-size: 14px;
        color: #666;
        line-height: 1.6;
        margin-bottom: 16px;
      }
      
      .version-features {
        background: #f7f9fc;
        border-radius: 8px;
        padding: 16px;
        margin-top: 16px;
        
        h4 {
          font-size: 15px;
          font-weight: 600;
          color: #333;
          margin: 0 0 12px 0;
        }
        
        ul {
          margin: 0;
          padding-left: 20px;
          
          li {
            margin: 8px 0;
            color: #555;
            font-size: 14px;
            line-height: 1.6;
          }
        }
      }
    }
    
    .version-actions {
      display: flex;
      flex-direction: column;
      gap: 12px;
      padding-top: 16px;
      border-top: 1px solid #f0f0f0;
    }
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10px);
  }
  60% {
    transform: translateY(-5px);
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4);
  }
  50% {
    box-shadow: 0 6px 20px rgba(255, 77, 79, 0.6);
  }
  100% {
    box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4);
  }
}
</style>

<style lang="less">
.version-modal-wrapper {
  .ant-modal-header {
    display: none;
  }
  
  .ant-modal-body {
    padding: 24px;
  }
  
  .ant-modal-close {
    top: 16px;
    right: 16px;
  }
}
</style>

