package com.vanvov.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志记录对象 sys_opera_log
 *
 * @author vanv
 * @date 2023-06-02
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("sys_opera_log")
public class SysOperaLog implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模块标题
     */
    private String title;

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    private Integer businessType;

    /**
     * 方法名称
     */
    private String method;

    /**
     * 请求方式
     */
    private String requestMethod;

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    private Integer operatorType;

    /**
     * 账号
     */
    private String userName;

    /**
     * IP
     */
    private String ip;

    /**
     * 地点
     */
    private String location;

    /**
     * 请求参数
     */
    private String operaParam;

    /**
     * 响应结果
     */
    private String details;

    /**
     * 操作状态（0正常 1异常）
     */
    private Integer status;

    /**
     * 时间
     */
    private Date operaTime;

}
