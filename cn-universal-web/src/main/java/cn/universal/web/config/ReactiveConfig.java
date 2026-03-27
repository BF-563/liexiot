/// *
// *
// * Copyright (c) 2025, LiexIoT. All Rights Reserved.
// *
// * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆?// * @Author: gitee.com/LiexIoT
// * @Email: wo8335224@gmail.com
// * @Wechat: outlookFil
// *
// *
// */
//
// package cn.universal.web.config;
//
// import io.netty.channel.EventLoopGroup;
// import io.netty.channel.nio.NioEventLoopGroup;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.reactive.config.EnableWebFlux;
// import org.springframework.web.reactive.config.WebFluxConfigurer;
// import reactor.core.scheduler.Scheduler;
// import reactor.core.scheduler.Schedulers;
//
/// **
// * 鍝嶅簲寮忕紪绋嬮厤缃?- Spring Boot 3.5 鏂扮壒鎬?// *
// * 鍝嶅簲寮忕紪绋嬩紭鍔匡細
// * 1. 闈為樆濉濱/O锛氭彁楂樺苟鍙戝鐞嗚兘鍔?// * 2. 鑳屽帇澶勭悊锛氳嚜鍔ㄥ鐞嗘祦閲忔帶鍒?// * 3. 璧勬簮鏁堢巼锛氬噺灏戠嚎绋嬪崰鐢?// * 4. 閫傚悎IoT锛氬ぇ閲忚澶囪繛鎺ュ拰娑堟伅澶勭悊
// */
// @Slf4j
// @Configuration
// @EnableWebFlux
// public class ReactiveConfig implements WebFluxConfigurer {
//
//    /**
//     * 铏氭嫙绾跨▼璋冨害鍣?- 鐢ㄤ簬鍝嶅簲寮忔祦澶勭悊
//     */
//    @Bean("virtualThreadScheduler")
//    public Scheduler virtualThreadScheduler() {
//        return Schedulers.fromExecutorService(
//            java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()
//        );
//    }
//
//    /**
//     * 浜嬩欢寰幆缁?- 鐢ㄤ簬Netty鏈嶅姟鍣?//     */
//    @Bean("eventLoopGroup")
//    public EventLoopGroup eventLoopGroup() {
//        // 浣跨敤铏氭嫙绾跨▼浼樺寲浜嬩欢寰幆
//        return new NioEventLoopGroup(
//            Runtime.getRuntime().availableProcessors(),
//            r -> {
//                Thread t = Thread.ofVirtual()
//                    .name("netty-eventloop-", 0)
//                    .unstarted(r);
//                t.setDaemon(true);
//                return t;
//            }
//        );
//    }
//
//    /**
//     * 鍝嶅簲寮廤ebSocket閰嶇疆
//     */
//    @Bean
//    public WebSocketConfig webSocketConfig() {
//        return new WebSocketConfig();
//    }
//
//    /**
//     * WebSocket閰嶇疆绫?//     */
//    public static class WebSocketConfig {
//        // WebSocket鐩稿叧閰嶇疆
//        // 鍙互娣诲姞WebSocket澶勭悊鍣ㄣ€佹嫤鎴櫒绛?//    }
// }

