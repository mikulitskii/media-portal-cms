package com.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Элемент рейтинга популярного контента за текущий час (из Redis Sorted Set).
 */
@Schema(description = "Популярный материал из рейтинга просмотров")
public class PopularContentItem {

    @Schema(description = "Тип контента (ARTICLE, VIDEO, PODCAST)", example = "ARTICLE")
    private String contentType;

    @Schema(description = "Идентификатор материала", example = "1")
    private Long contentId;

    @Schema(description = "Заголовок материала", example = "Введение в Spring Boot")
    private String title;

    @Schema(description = "Количество просмотров за текущий час", example = "15")
    private long views;

    public PopularContentItem() {
    }

    public PopularContentItem(String contentType, Long contentId, String title, long views) {
        this.contentType = contentType;
        this.contentId = contentId;
        this.title = title;
        this.views = views;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getViews() {
        return views;
    }

    public void setViews(long views) {
        this.views = views;
    }
}