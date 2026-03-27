<template>
  <div class="right-content-wrapper">
    <a-space size="default" class="header-actions">
      <!-- <a-tooltip placement="bottom">
        <template slot="title">
          婧愮爜鍦板潃
        </template>
        <a-icon type="gitee" @click="toGitee" :style="{ fontSize: '20px' }"/>
      </a-tooltip> -->
      <a-tooltip placement="bottom">
        <template slot="title">
          鏂囨。鍦板潃
        </template>
        <a-icon type="book" @click="toDoc" :style="{ fontSize: '20px' }"/>
      </a-tooltip>
      <screenfull/>
      <notice-icon />
      <version-log />
      <!-- 鍥介檯鍖栧紑鍏?-->
      <select-lang :class="prefixCls" />
      <avatar-dropdown :menu="showMenu" :current-user="currentUser"/>
    </a-space>
  </div>
</template>

<script>
import AvatarDropdown from './AvatarDropdown'
import NoticeIcon from '@/components/NoticeIcon'
import VersionLog from '@/components/VersionLog'
import Screenfull from '@/components/Screenfull'
import SelectLang from '@/components/SelectLang'
import {mapGetters} from 'vuex'

export default {
  name: 'RightContent',
  components: {
    AvatarDropdown,
    NoticeIcon,
    VersionLog,
    Screenfull,
    SelectLang
  },
  props: {
    prefixCls: {
      type: String,
      default: 'ant-pro-global-header-index-action'
    },
    isMobile: {
      type: Boolean,
      default: () => false
    },
    topMenu: {
      type: Boolean,
      required: false,
      default: false
    },
    theme: {
      type: String,
      required: false,
      default: 'light'
    }
  },
  computed: {
    ...mapGetters([
      'avatar',
      'nickname'
    ]),
    currentUser() {
      return {
        name: this.nickname,
        avatar: this.avatar
      }
    }
  },
  data() {
    return {
      showMenu: true,
      docUrl: 'https://docs.liexiot.cc/',
      gitee: 'https://gitee.com/LiexIoT/Universal-IoT-Java'
    }
  },
  methods: {
    toDoc() {
      window.open(this.docUrl)
    },
    toGitee() {
      window.open(this.gitee)
    }
  }
}
</script>

<style lang="less" scoped>
.right-content-wrapper {
  display: flex !important;
  align-items: center !important;
  height: 64px !important;
  width: 100% !important;

  // 寮哄埗鍙冲榻?  justify-content: flex-end !important;
  margin-left: auto !important;

  .header-actions {
    display: flex !important;
    align-items: center !important;
    justify-content: flex-end !important;
    gap: 12px !important;
    height: 100% !important;

    // 纭繚鎵€鏈夊瓙鍏冪礌鍨傜洿灞呬腑鍜屾按骞冲榻?    > * {
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      height: 32px !important;
      min-width: 32px !important;
    }

    // 鍥炬爣鐗规畩澶勭悊
    .anticon {
      display: flex !important;
      align-items: center !important;
      justify-content: center !important;
      font-size: 20px !important;
      line-height: 1 !important;
    }
  }

  // 鍝嶅簲寮忛€傞厤
  @media (max-width: 768px) {
    padding-right: 4px;

    .header-actions {
      gap: 8px !important;
    }
  }
}
</style>

<style lang="less">
// 鍏ㄥ眬鏍峰紡锛岀‘淇濆湪ProLayout涓篃鑳芥纭彸瀵归綈
.ant-pro-global-header .right-content-wrapper {
  margin-left: auto !important;
  justify-content: flex-end !important;
}

// 纭繚ProLayout鐨勫彸渚у唴瀹瑰尯鍩熸纭榻?.ant-pro-global-header-index-right {
  display: flex !important;
  align-items: center !important;
  justify-content: flex-end !important;
  margin-left: auto !important;
}
</style>
