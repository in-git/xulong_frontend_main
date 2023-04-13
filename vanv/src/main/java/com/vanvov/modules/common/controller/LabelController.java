package com.vanvov.modules.common.controller;

import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/4/10
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/sunlux/esl/item")
public class LabelController {
    @GetMapping("fetch")
    public Object fetch(@RequestParam("appid") String id, @RequestParam("clientid") String client, @RequestParam("nlast") Integer nlast, Long ts, @RequestParam("sign") String sign) {
        log.info("nlast = {}", nlast);
        //String response = "{\"State\":\"Done\",\"Message\":\"获取成功\",\"Number\":\"\",\"Data\":{\"Id\":\"1636619635866603520\",\"ItemCode\":\"00001\",\"ItemName\":\"海鲜\",\"LabelPicture\":{\"X\":0,\"Y\":400,\"Width\":800,\"Height\":880,\"PictureUrl\":\"https://fuss10.elemecdn.com/e/5d/4a731a90594a4af544c0c25941171jpeg.jpeg\",\"PictureName\":\"大闸蟹\"},\"LabelVideo\":{\"X\":0,\"Y\":0,\"Width\":800,\"Height\":400,\"VideoList\":[{\"VideoNo\":1,\"VideoUrl\":\"http://clips.vorwaerts-gmbh.de/big_buck_bunny.mp4\",\"VideoName\":\"big_buck_bunny.mp4\"},{\"VideoNo\":2,\"VideoUrl\":\"https://www.w3schools.com/html/movie.mp4\",\"VideoName\":\"movie.mp4\"}]},\"Nlast\":36},\"Level\":0,\"ErrorColumn \":null}";
        //String response = "{\"State\":\"Done\",\"Message\":\"获取成功\",\"Number\":\"\",\"Data\":\"{\\\"Id\\\":\\\"c4c2dee3021d46889561ef6983dd8c4d\\\",\\\"ItemCode\\\":\\\"00002\\\",\\\"ItemName\\\":\\\"测试\\\",\\\"LabelPicture\\\":{\\\"X\\\":0,\\\"Y\\\":480,\\\"Width\\\":500,\\\"Height\\\":759,\\\"PictureUrl\\\":\\\"http://b.hiphotos.baidu.com/image/pic/item/e824b899a9014c08878b2c4c0e7b02087af4f4a3.jpg\\\",\\\"PictureMD5\\\":\\\"5496F2D7360BF8E07B07D23BF0503DBC\\\",\\\"PictureName\\\":\\\"e824b899a9014c08878b2c4c0e7b02087af4f4a3.jpg\\\"},\\\"LabelVideo\\\":{\\\"X\\\":0,\\\"Y\\\":0,\\\"Width\\\":800,\\\"Height\\\":480,\\\"VideoList\\\":[{\\\"VideoNo\\\":1,\\\"VideoUrl\\\":\\\"http://note-server.work/web_disk/factory/PAVO221206/Test_wen/2303303900000000_20230330104428423.mp4\\\",\\\"VideoName\\\":\\\"2303303900000000_20230330104428423.mp4\\\",\\\"VideoMD5\\\":\\\"9E06D4AB56BA815451024B94F9DC4497\\\"}]},\\\"Nlast\\\":36}\",\"Level\":0,\"ErrorColumn\":null}";
        String response = "{\"State\":\"Done\",\"Message\":\"获取成功\",\"Number\":\"\",\"Data\":\"{\\\"Id\\\":\\\"c4c2dee3021d46889561ef6983dd8c4d\\\",\\\"ItemCode\\\":\\\"00002\\\",\\\"ItemName\\\":\\\"绿色水果青瓜\\\",\\\"LabelPicture\\\":{\\\"X\\\":0,\\\"Y\\\":480,\\\"Width\\\":800,\\\"Height\\\":533,\\\"PictureUrl\\\":\\\"http://192.168.0.101/profile/upload/common/bbf893f792f03a54408b3b7a7ebf0jpeg.jpeg\\\",\\\"PictureMD5\\\":\\\"5496F2D7360BF8E07B07D23BF0503DBC\\\",\\\"PictureName\\\":\\\"bbf893f792f03a54408b3b7a7ebf0jpeg.jpeg\\\"},\\\"LabelVideo\\\":{\\\"X\\\":0,\\\"Y\\\":0,\\\"Width\\\":800,\\\"Height\\\":480,\\\"VideoList\\\":[{\\\"VideoNo\\\":1,\\\"VideoUrl\\\":\\\"http://192.168.0.101/profile/upload/common/e00d5cc2-1def-4566-a2e1-89b0ad6e294f.mp4\\\",\\\"VideoName\\\":\\\"e00d5cc2-1def-4566-a2e1-89b0ad6e294f.mp4\\\",\\\"VideoMD5\\\":\\\"9E06D4AB56BA815451024B94F9DC4497\\\"}]},\\\"Nlast\\\":32}\",\"Level\":0,\"ErrorColumn\":null}";
        System.out.println("response = " + response);
        return JSON.parseObject(response);
    }
}