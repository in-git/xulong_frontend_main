package com.vanvov.modules.template.enums;


/**  
* @author mds 
* @DateTime 2022年3月14日 下午3:38:21 
* @Comment 模板状态         
*/
public enum TemplateStatus {
	
	/**未绘制*/
	NOT("0"), 
	
	/**已绘制*/
	DRAWN("1");
	
	private String val;

    public String getVal() {
        return val;
    }

    TemplateStatus(String val) {
        this.val = val;
    }
}
