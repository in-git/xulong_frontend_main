package com.vanvov.modules.template.vo;

import lombok.Data;

/**  
* @author mds 
* @DateTime 2022年3月17日 下午3:48:11 
* @Comment  价签、商品、图片        
*/
@Data
public class TagPhotoVo {
	//价签Id
	private Long tagId;
	//商品Id
	private Long goodsId;
	 //价签图片
	private String tagPhoto;
}
