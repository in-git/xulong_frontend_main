package com.vanvov.modules.template.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.common.utils.file.ImageBackendingUtils;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.enums.TemplateStatus;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.DictionaryVo;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.template.vo.TagPhotoVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * 模板管理Service业务层处理
 *
 * @author vanv
 * @date 2022-03-11
 */
@Slf4j
@Service
public class EptTemplateServiceImpl extends ServiceImpl<EptTemplateMapper, EptTemplate> implements IEptTemplateService {

	private static final String PREVIEW_IMAGE_FORMAT = "bmp";

	private static final int DEFAULT_QR_CODE_WIDTH = 200;
	private static final int DEFAULT_QR_CODE_HEIGHT = 200;

	@Autowired
	private IEptPriceTagService iEptPriceTagService;

	@Override
	public TableDataInfo<EptTemplateVo> queryPageList(EptTemplateQueryBo bo) {
		Page<EptTemplateVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
		return PageUtils.buildDataInfo(result);
	}

	@Override
	public List<EptTemplateVo> queryList(EptTemplateQueryBo bo) {
		Page<EptTemplateVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
		return result.getRecords();
	}

	@Override @Transactional(rollbackFor = Exception.class)
	public boolean saveTemplate(EptTemplate bean) {
		// TODO Auto-generated method stub
		bean.setTemplateStatus(TemplateStatus.DRAWN.getVal());

		if(StrUtil.isBlank(bean.getTemplateData()) || StrUtil.equals(bean.getTemplateData(), "{}")) {
			bean.setTemplateStatus(TemplateStatus.NOT.getVal());
		}

		this.save(bean);

		EptTemplate temp = this.baseMapper.selectById(bean.getTemplateId());
		String tempCode = "MB" + StrUtil.fillBefore(String.valueOf(temp.getAutoNum()), '0', 4);
		return this.lambdaUpdate().set(EptTemplate::getTemplateCode, tempCode).eq(EptTemplate::getTemplateId, bean.getTemplateId()).update();
	}

	@Override @Transactional(rollbackFor = Exception.class)
	public boolean updateTemplate(EptTemplateEditBo bo) {
		// TODO Auto-generated method stub
		EptTemplate update = BeanUtil.toBean(bo, EptTemplate.class);
		update.setTemplateStatus(TemplateStatus.DRAWN.getVal());
		if(StrUtil.isBlank(update.getTemplateData()) || StrUtil.equals(update.getTemplateData(), "{}")) {
			//当TemplateData为""或null时数据库会报错
			update.setTemplateData("{}");
			update.setTemplateStatus(TemplateStatus.NOT.getVal());
		}
		iEptPriceTagService.updatePriceTagPhoto(bo.getTagPhotos());
		return this.updateById(update);
	}

//	/**
//	 * @author zsj
//	 * @DateTime 2022年9月13日 上午09:44:26
//	 * @serverComment
//	 *			预览模板（展示图片）
//	 * @param jsonTplMetaData 前端传来的（新绘）模板的元数据信息（宽度、高度等）
//	 * @return String
//	 *          预览图片的url（返给前端显示出来）
//	 */
//	@Override
//	public String previewTemplate(JSONObject jsonTplMetaData) throws IOException, NoSuchFieldException, IllegalAccessException {
//		String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);
//
//		if (strArrayPrepared == null) {
//			return "";
//		}
//
//		//JSONObject.parseObject(jsonTplMetaData.getString("stage"))会报错-实参的结果是由=号分割的LinkedHashMap结构！
//		JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");
//
//		int iTplWidth = jsonStage.getIntValue("w");
//		int iTplHeight = jsonStage.getIntValue("h");
//
//		// （内嵌的）框型的起始点坐标
//		int iX, iY;
//
//		Color colorShapeBG = null, colorBorder = null, colorText;
//		Font fontForText;
//        FontMetrics fontMetrics;
//        String strFontFamily, strFontSize;
//        int iFontSize;
//
//		// 1.处理（底图）模板的描绘......
//
//		// 新建画布（底图）
//		BufferedImage image = new BufferedImage(iTplWidth, iTplHeight, BufferedImage.TYPE_INT_BGR);
//		Graphics2D g2D = image.createGraphics(); //创建画笔
//
//		// 为模板画（白色）背景色（默认黑色）
//		g2D.setColor(Color.WHITE);
//		g2D.fillRect(0, 0, iTplWidth, iTplHeight);
//
//		// 2.处理内嵌图形/文本等的描绘......
//
//		//List<EmbeddedRegion> templateList = JSONObject.parseArray(jsonTplMetaData.getJSONArray("templateList").toJSONString(), EmbeddedRegion.class);
//		List<EmbeddedRegion> templateList = jsonTplMetaData.getJSONArray("templateList").toJavaList(EmbeddedRegion.class);
//		templateList.sort(new RegionComparator());
//
//		//=====对于每个内嵌图形逐一处理...=====
//
//		String strShapeType, strBorderColor, strText, strTextColor, strBgColor;
//		int iShapeWidth, iShapeHeight, iBorderWidth/*, iBorderRadius*/;
//		boolean bHasBorder;
//
//		for (EmbeddedRegion regionLocal : templateList) {
//			strShapeType = regionLocal.getShapeClass(); //jsonImgData.getString("class");
//			iShapeWidth = regionLocal.getWidth(); //jsonImgData.getIntValue("width");
//			iShapeHeight = regionLocal.getHeight(); //"height"
//
//			bHasBorder = regionLocal.isHasBorder();
//			strBorderColor = regionLocal.getBorderColor(); //"borderColor"
//			iBorderWidth = regionLocal.getBorderWidth(); //"borderWidth"
//			//iBorderRadius = regionLocal.getBorderRadius(); //备用
//			strText = regionLocal.getText(); //"text"
//			strTextColor = regionLocal.getTextColor(); //"textColor"
//			strBgColor = regionLocal.getBgColor(); //"bgcolor"
//
//			strFontFamily = regionLocal.getFontFamily(); //字体名称（例如zfull，表示Zfull-GB）
//			strFontSize = regionLocal.getFontSize(); //字体大小（例如，18px）
//
//			if (StrUtil.isNotEmpty(strFontSize)) {
//				iFontSize = Integer.parseInt(strFontSize); //现传字面数字了（原实现："18px"->"18"->18；不排除以后继续附加px）
//			} else {
//				iFontSize = TEXT_FONTSIZE_DEFAULT; //没有提供，则设置为默认值
//			}
//
//			if (StrUtil.isNotEmpty(strBgColor)) {
//				if (strBgColor.equals("transparent")) {
//					colorShapeBG = Color.WHITE; //框型背景色
//				} else {
//					colorShapeBG = (Color) Color.class.getField(strBgColor).get(null); //...
//				}
//			}
//
//            if (StrUtil.isNotEmpty(strBorderColor)) {
//                colorBorder = (Color) Color.class.getField(strBorderColor).get(null); //框型边缘色
//            }
//
//			colorText = (Color) Color.class.getField(strTextColor).get(null); //文本前景色
//
//			// 2.1处理内嵌框型的描绘...
//
//			iX = regionLocal.getOffsetX();
//			iY = regionLocal.getOffsetY();
//
//			if (bHasBorder) {
//			    if (colorBorder != null) {
//                    g2D.setColor(colorBorder);
//                }
//
//				g2D.setStroke(new BasicStroke(iBorderWidth)); //框型的边缘粗度
//			}
//
//			switch (strShapeType) {
//				case "rect": //矩形
//					// 绘制框型的外观（边线）
//					g2D.drawRect(iX, iY, iShapeWidth, iShapeHeight);
//
//					// 为此框型填充底色（默认白色）
//					g2D.setColor(colorShapeBG);
//					if (strBgColor.equals("transparent")) {
//						g2D.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0));
//					}
//					g2D.fillRect(iX + 1, iY + 1, iShapeWidth - 1, iShapeHeight - 1); //偏移1是因为左上角两条边线显示不出
//					break;
//				case "oval": //椭圆（圆形为其特例，即width=height时的椭圆）
//					// ...
//					g2D.drawOval(iX, iY, iShapeWidth, iShapeHeight);
//
//					// ...
//					g2D.setColor(colorShapeBG);
//					g2D.fillOval(iX, iY, iShapeWidth, iShapeHeight);
//					break;
//				case "arc": //弧形
//					// ...
//					g2D.drawArc(iX, iY, iShapeWidth, iShapeHeight, 30, 60); //测试数据（待接收传参）
//
//					// ...
//					g2D.setColor(colorShapeBG);
//					g2D.fillArc(iX, iY, iShapeWidth, iShapeHeight, 30, 60); //...
//					break;
//				case "roundRect": //圆角矩形
//					// ...
//					g2D.drawRoundRect(iX, iY, iShapeWidth, iShapeHeight, 40, 80); //...
//
//					// ...
//					g2D.setColor(colorShapeBG);
//					g2D.fillRoundRect(iX, iY, iShapeWidth, iShapeHeight, 40, 80); //...
//					break;
//				case "polyGon": //多边形
//					// 以六边形为例
//					Polygon polygon = new Polygon(new int[]{10, 180, 90, 110, 130, 50}, new int[]{15, 55, 95, 115, 135, 180}, 6); //...
//					// ...
//					g2D.drawPolygon(polygon);
//
//					// ...
//					g2D.setColor(colorShapeBG);
//					g2D.fillPolygon(polygon);
//					break;
//				default:
//					break;
//			}
//
//			// 2.2处理内嵌文本的描绘...
//
//			if (StrUtil.isNotEmpty(strText)) {
//				if (strFontFamily.toLowerCase().equals("zfull")) {
//					fontForText = new Font("Zfull-GB", Font.PLAIN, iFontSize);
//				} else {
//					fontForText = new Font(strFontFamily, Font.PLAIN, iFontSize);
//				}
//
//				AttributedString attrString = new AttributedString(strText);
//				attrString.addAttribute(TextAttribute.FONT, fontForText);
//				attrString.addAttribute(TextAttribute.FOREGROUND, colorText);
//
//				// 其他可能用到的属性（待接收传参）...例如：
//				//attrString.addAttribute(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
//				//attrString.addAttribute(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
//
//				fontMetrics = g2D.getFontMetrics(fontForText);
//				//int iTextWidth = fontMetrics.stringWidth(strText);
//				int iFontHeight = fontMetrics.getHeight();
//
//				// 使文本位置居中（或者接收传参）...
//				//int iTextWidthTrimed = (iShapeWidth - iTextWidth) / 2;
//				//int iTextHeightTrimed = (iShapeHeight - iFontHeight) / 2;
//				//g2D.drawString(attrString.getIterator(), iX + iTextWidthTrimed, iY + iTextHeightTrimed);
//
//				// 使文本从内嵌框型的左上角开始绘制（或者接收传参）...
//				g2D.drawString(attrString.getIterator(), iX, iY + Math.round(0.8 * iFontHeight)); //纵向调整（使得文本落于框型内）
//			}
//		}
//
//		g2D.dispose(); //释放画笔资源
//
//		ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));
//
//		///ByteArrayOutputStream byteArrayOS = new ByteArrayOutputStream();
//
//		///ImageIO.write(image, PREVIEW_IMAGE_FORMAT, byteArrayOS);
//		///byte[] bytes = byteArrayOS.toByteArray();
//
//		///return String.format("data:image/jpeg;base64,%s", Base64.getEncoder().encodeToString(bytes).trim());
//
//		return strArrayPrepared[1];
//	}
//
	/**
	 * @author zsj
	 * @DateTime 2022年9月27日 上午10:12:58
	 * @serverComment
	 *			预览模板（展示图片）
	 * @param jsonTplMetaData 前端传来的（新绘）模板的元数据信息（宽度、高度等）
	 * @return String
	 *          预览图片的url（返给前端显示出来）
	 */
	@Override
	public String previewTemplate(JSONObject jsonTplMetaData) throws NoSuchFieldException, IllegalAccessException, IOException, WriterException {

		String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

		if (strArrayPrepared == null) {
			return "";
		}

		JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

		int iTplWidth = jsonStage.getIntValue("w");
		int iTplHeight = jsonStage.getIntValue("h");

		// 1.处理（底图）模板的描绘......

		// 新建画布（底图）
		BufferedImage image = new BufferedImage(iTplWidth, iTplHeight, BufferedImage.TYPE_INT_BGR);
		Graphics2D g2D = image.createGraphics(); //创建画笔

		// 为模板画（白色）背景色（默认黑色）
		g2D.setColor(Color.WHITE);
		g2D.fillRect(0, 0, iTplWidth, iTplHeight);

		// 2.处理内嵌图形（文本）、条形码、二维码等的描绘......

		String strShapeType; //形状类别

		List<EmbeddedRegion> templateList = jsonTplMetaData.getJSONArray("templateList").toJavaList(EmbeddedRegion.class);
		templateList.sort(new RegionComparator());

		//=====对于每个内嵌图形逐一处理...=====

		for (EmbeddedRegion regionLocal : templateList) {
			strShapeType = regionLocal.getShapeClass().toLowerCase(); //jsonImgData.getString("class");

			if (strShapeType.equals("rect")) {
				image = ImageBackendingUtils.shapeDraw(image, regionLocal);
				continue;
			}

			//Sep 30，2022 Fri 16:02
			if (strShapeType.contains("text")) {
				image = ImageBackendingUtils.textDraw(image, regionLocal);
				continue;
			}

			if (strShapeType.contains("barcode")) {
				image = ImageBackendingUtils.barcodeDraw(image, regionLocal);
				continue;
			}

			if (strShapeType.contains("qrcode")) {
				if (strShapeType.equalsIgnoreCase("d-qrcode")) {
					regionLocal.setText("http://www.xl-scan.cn/"); //对于预览功能而言，显示静态信息（不设文本值，后续逻辑会出异常！）
				}

				image = ImageBackendingUtils.qrcodeDraw(image, regionLocal);
			}
		}

		g2D.dispose(); //释放画笔资源

		ImageIO.write(image, PREVIEW_IMAGE_FORMAT, new File(strArrayPrepared[0]));

		return strArrayPrepared[1];
	}

	/**
	 * @author zsj
	 * @DateTime 2022年9月21日 上午10:12:08
	 * @serverComment
	 *			产生、预览条形码（展示图片）
	 * @param jsonBarCodesMetaData 前端传来的（新绘）条形码的元数据信息（文本、宽度、高度，前景色/背景色等）
	 * @return String
	 *          图片的url字符串（返给前端）
	 */
	@Override
	public String previewBarCodes(JSONObject jsonBarCodesMetaData) throws IllegalAccessException, NoSuchFieldException, IOException {
		String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

		if (strArrayPrepared == null) {
			return "";
		}

		JSONObject jsonStage = jsonBarCodesMetaData.getJSONObject("stage");
		System.out.println(jsonStage+"jsonStage");
		int iPicWidth = jsonStage.getIntValue("w");
		int iPicHeight = jsonStage.getIntValue("h");

		JSONArray barsArray = jsonBarCodesMetaData.getJSONArray("templateList");

		int iScale = barsArray.size();

		int iScaleValid = 0; //去掉接收的数据中showText为false的不予处理的条形码的个数

		JSONObject parsedObjTemp, barCodeConfigTemp;

		for (int i = 0; i < iScale; i++) {
			//parsedObjTemp = JSONObject.parseObject(barsArray.get(i).toString()); //barsArray.get(i).toString()会把冒号变成等号（导致非法JSON格式异常），下同
			parsedObjTemp = (JSONObject)JSONObject.toJSON(barsArray.get(i));
			barCodeConfigTemp = parsedObjTemp.getJSONObject("barcodeConfig");

			if (barCodeConfigTemp.getBooleanValue("showText")) {
				iScaleValid++;
			}
		}

		String[] codeValue = new String[iScaleValid];
		int[] codeStartX = new int[iScaleValid], codeStartY = new int[iScaleValid];
		int[] barWidth = new int[iScaleValid], barHeight = new int[iScaleValid];
		String[] barFGColor = new String[iScaleValid];
		String[] barBGColor = new String[iScaleValid];

		int iIndex = 0, iIndexValid = 0;

		while (iIndexValid < iScaleValid) {
			parsedObjTemp = (JSONObject)JSONObject.toJSON(barsArray.get(iIndex));
			barCodeConfigTemp = parsedObjTemp.getJSONObject("barcodeConfig");

			if (barCodeConfigTemp.getBooleanValue("showText")) {
				codeValue[iIndexValid] = barCodeConfigTemp.getString("bartext");
				codeStartX[iIndexValid] = parsedObjTemp.getIntValue("x");
				codeStartY[iIndexValid] = parsedObjTemp.getIntValue("y");
				barWidth[iIndexValid] = barCodeConfigTemp.getIntValue("w");
				barHeight[iIndexValid] = barCodeConfigTemp.getIntValue("h");
				barFGColor[iIndexValid] = barCodeConfigTemp.getString("lineColor");
				barBGColor[iIndexValid] = barCodeConfigTemp.getString("bgcolor");

				iIndexValid++;
			}

			iIndex++;
		}

		ImageBackendingUtils.getBarCodesFilePath(iPicWidth, iPicHeight, codeValue, codeStartX, codeStartY, barWidth, barHeight, barFGColor, barBGColor, strArrayPrepared[0]);

		return strArrayPrepared[1];
	}

	/**
	 * @author zsj
	 * @DateTime 2022年9月22日 上午8:45:58
	 * @serverComment
	 *			产生、预览（单一）条形码（展示图片）
	 * @param jsonBarCodeMetaData 前端传来的（新绘）条形码的元数据信息（文本、宽度、高度，前景色/背景色等）
	 * @return String
	 *          图片的url字符串（返给前端）
	 */
	@Override
	public String previewBarCode(JSONObject jsonBarCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException {
		String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

		if (strArrayPrepared == null) {
			return "";
		}

		boolean bShowText = jsonBarCodeMetaData.getBooleanValue("showText");

		int barWidth = jsonBarCodeMetaData.getIntValue("w");
		int barHeight = jsonBarCodeMetaData.getIntValue("h");

		String codeValue = jsonBarCodeMetaData.getString("bartext");
		String barFGColor = jsonBarCodeMetaData.getString("lineColor");
		String barBGColor = jsonBarCodeMetaData.getString("bgcolor");

		ImageBackendingUtils.getBarCodeFilePath(codeValue, barWidth, barHeight, barFGColor, barBGColor, bShowText, strArrayPrepared[0]);

		return strArrayPrepared[1];
	}

	/**
	 * @author zsj
	 * @DateTime 2022年9月22日 下午13:01:43
	 * @serverComment
	 *			产生、预览（单一）二维码（展示图片）
	 * @param jsonQrCodeMetaData 前端传来的（新绘）二维码的元数据信息（文本、宽度、高度，前景色/背景色等）
	 * @return String
	 *          图片的url字符串（返给前端）
	 */
	@Override
	public String previewQrCode(JSONObject jsonQrCodeMetaData) throws IllegalAccessException, NoSuchFieldException, IOException, WriterException {
		String[] strArrayPrepared = ImageBackendingUtils.preparePreview(PREVIEW_IMAGE_FORMAT);

		if (strArrayPrepared == null) {
			return "";
		}

		String strContent = jsonQrCodeMetaData.getString("text");
		Integer iMargin = jsonQrCodeMetaData.getInteger("margin"); //Oct 24，2022 Mon 9:10
		String strFGColor = jsonQrCodeMetaData.getString("textColor");
		String strBGColor = jsonQrCodeMetaData.getString("bgcolor");

		//ImageBackendingUtils.getQrCodeFilePath(strContent, DEFAULT_QR_CODE_WIDTH, DEFAULT_QR_CODE_HEIGHT, strFGColor, strBGColor, strArrayPrepared[0]);
		ImageBackendingUtils.getQrCodeFilePath(strContent, DEFAULT_QR_CODE_WIDTH, DEFAULT_QR_CODE_HEIGHT, iMargin, strFGColor, strBGColor, strArrayPrepared[0]); //Oct 24，2022 Mon 9:10

		return strArrayPrepared[1];
	}

	/**
	 * @author zsj
	 * @DateTime 2022年9月23日 上午11:58:53
	 * @serverComment
	 *			取字典值
	 * @param jsonTplMetaData 前端传来的json信息
	 * @return String[]
	 *          对应的字典值数组，0：分辨率的标识值；1：颜色的标识值
	 */
	@Override
	public String[] getDictValueByTypeLabel(JSONObject jsonTplMetaData) {
		String[] strArrayRet = new String[2];

		JSONObject jsonStage = jsonTplMetaData.getJSONObject("stage");

		DictionaryVo dictVoByMapping;
		dictVoByMapping = this.baseMapper.getDictVoByMapping("tag_resolution", new String[]{jsonStage.getString("w"), jsonStage.getString("h")}, false);

		if (dictVoByMapping == null) {
			return null;
		}

		strArrayRet[0] = dictVoByMapping.getDictValue();

		dictVoByMapping = this.baseMapper.getDictVoByMapping("tag_color", new String[]{jsonStage.getString("deviceColor")}, false);

		if (dictVoByMapping == null) { //数据表的template_color是必填项，且没有默认值，所以只得返回null（外层调用方退出持久化操作）
			return null;
		}

		strArrayRet[1] = dictVoByMapping.getDictValue();

		return strArrayRet;
	}

	/**
	 * @author zsj
	 * 根据模板标识获取与其关联的所有价签的图片对象VO的列表
	 * @param templateId 模板id
	 * @return TagPhotoVo对象列表
	 * @remark Oct 02, 2022 Sun 17:18
	 */
	@Override
	public List<TagPhotoVo> getTagPricePhotos(Long templateId) {
		return this.baseMapper.getTagPricePhotos(templateId);
	}
}
