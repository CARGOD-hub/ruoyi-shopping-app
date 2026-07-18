package com.ruoyi.mall.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 商品评价（评论）对象 eb_store_product_reply
 * 
 * @author ruoyi
 * @date 2026-07-08
 */
public class EbStoreProductReply extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 评论ID */
    private Long id;

    /** 商品ID */
    @Excel(name = "商品ID")
    private Long productId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 商品分数 */
    @Excel(name = "商品分数")
    private Integer productScore;

    /** 服务分数 */
    @Excel(name = "服务分数")
    private Integer serviceScore;

    /** 商品符合度评分 */
    @Excel(name = "商品符合度评分")
    private Integer conformityScore;

    /** 店家服务态度评分 */
    @Excel(name = "店家服务态度评分")
    private Integer serviceAttitudeScore;

    /** 快递配送速度评分 */
    @Excel(name = "快递配送速度评分")
    private Integer deliverySpeedScore;

    /** 评论内容 */
    @Excel(name = "评论内容")
    private String comment;

    /** 评价图片URL */
    @Excel(name = "评价图片URL")
    private String images;

    /** 商品规格属性值,多个,号隔开 */
    @Excel(name = "商品规格")
    private String sku;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setProductId(Long productId) 
    {
        this.productId = productId;
    }

    public Long getProductId() 
    {
        return productId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setProductScore(Integer productScore) 
    {
        this.productScore = productScore;
    }

    public Integer getProductScore() 
    {
        return productScore;
    }

    public void setServiceScore(Integer serviceScore) 
    {
        this.serviceScore = serviceScore;
    }

    public Integer getServiceScore() 
    {
        return serviceScore;
    }

    public void setConformityScore(Integer conformityScore) 
    {
        this.conformityScore = conformityScore;
    }

    public Integer getConformityScore() 
    {
        return conformityScore;
    }

    public void setServiceAttitudeScore(Integer serviceAttitudeScore) 
    {
        this.serviceAttitudeScore = serviceAttitudeScore;
    }

    public Integer getServiceAttitudeScore() 
    {
        return serviceAttitudeScore;
    }

    public void setDeliverySpeedScore(Integer deliverySpeedScore) 
    {
        this.deliverySpeedScore = deliverySpeedScore;
    }

    public Integer getDeliverySpeedScore() 
    {
        return deliverySpeedScore;
    }

    public void setComment(String comment) 
    {
        this.comment = comment;
    }

    public String getComment() 
    {
        return comment;
    }

    public void setImages(String images) 
    {
        this.images = images;
    }

    public String getImages() 
    {
        return images;
    }

    public void setSku(String sku) 
    {
        this.sku = sku;
    }

    public String getSku() 
    {
        return sku;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("productId", getProductId())
            .append("userId", getUserId())
            .append("productScore", getProductScore())
            .append("serviceScore", getServiceScore())
            .append("conformityScore", getConformityScore())
            .append("serviceAttitudeScore", getServiceAttitudeScore())
            .append("deliverySpeedScore", getDeliverySpeedScore())
            .append("comment", getComment())
            .append("images", getImages())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("sku", getSku())
            .toString();
    }
}
