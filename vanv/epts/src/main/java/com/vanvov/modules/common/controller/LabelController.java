package com.vanvov.modules.common.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/4/10
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/sunlux/esl")
public class LabelController {
    private final IEptMediaDeviceService iEptMediaDeviceService;

    /**
     * MQTT注册
     */
    @SneakyThrows
    @GetMapping(value = "mqtt/register")
    public void register(HttpServletResponse resp, @RequestParam("appid") String id, @RequestParam("sn") String client, Long ts, @RequestParam("sign") String sign) {
        JSONObject object = new JSONObject();
        object.put("State", "Done");
        object.put("Message", "SUCCESS");
        object.put("Number", "");

        JSONObject data = new JSONObject();
        String ip = "Y".equals(System.getProperty("domain", "N")) ? AddressUtils.getHostIp() : AddressUtils.getHostIPv4();
        data.put("mqtthost", ip);
        data.put("mqttport", "1883");
        data.put("username", "sunlux_lcd");
        data.put("password", "430490");
        data.put("client_id", "LCD_" + id);
        data.put("topic", "/epts/s2c/" + id + "/LCD");

        object.put("Data", data);
        byte[] bytes = JSON.toJSONBytes(object);
        resp.reset();
        resp.addHeader("Content-Length", "" + bytes.length);
        resp.setHeader("Connection", "keep-alive");
        resp.setContentType("application/octet-stream;charset=UTF-8");
        resp.getOutputStream().write(bytes);

        log.debug("{},{},{},{},{}", ts, sign, id, client, object);
    }


    /**
     * 价签详情
     */
    @SneakyThrows
    @GetMapping(value = "item/fetch")
    public void fetch(HttpServletResponse resp, @RequestParam("appid") String id, @RequestParam("clientid") String client, @RequestParam(name = "version", required = false) String version, @RequestParam(name = "protocol", required = false) String proto, @RequestParam("nlast") Integer nlast, Long ts, @RequestParam("sign") String sign) {
        boolean nProto = false;
        if (version != null && !version.isEmpty()) {
            Long nVersion = StrUtils.version2integer("1.3.0");
            Long tVersion = StrUtils.version2integer(version);
            nProto = tVersion >= nVersion;
        }

        JSONObject object = new JSONObject();
        object.put("State", "Done");
        object.put("Message", "SUCCESS");
        object.put("Number", "");

        JSONObject data = new JSONObject();

        if (nProto) {

            data.put("clientId", client);
            data.put("appId", id);
            data.put("name", id);
            data.put("nLast", nlast);

            iEptMediaDeviceService.newLcdUpdate(id, nlast, version, data);

            object.put("Data", data);
        } else {
            object.put("Level", 0);
            object.put("ErrorColumn", null);

            data.put("Id", client);
            data.put("ItemCode", id);
            data.put("ItemName", "RGB LCD");
            data.put("Nlast", nlast);

            iEptMediaDeviceService.lcdUpdate(id, nlast, version, data, (string) -> log.info("{},{},{},{},{},{}", ts, sign, id, client, nlast, object));

            object.put("Data", data.toJSONString());
        }
        byte[] bytes = JSON.toJSONBytes(object);
        resp.reset();
        resp.addHeader("Content-Length", "" + bytes.length);
        resp.setHeader("Connection", "keep-alive");
        resp.setContentType("application/octet-stream;charset=UTF-8");
        resp.getOutputStream().write(bytes);

        log.debug("timestamp:{}, sign:{}, tagCode:{}, version:{}, proto:{}, client:{}, NLast:{}, {}", ts, sign, id, version, proto, client, nlast, object);
    }
}