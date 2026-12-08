package com.teamt.dir.dto.amocrm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CatalogDto {
    private Long id;
    private String name;

    @JsonProperty("created_by")
    private Long createdBy;

    @JsonProperty("updated_by")
    private Long updatedBy;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;

    private Integer sort;
    private String type;

    @JsonProperty("can_add_elements")
    private Boolean canAddElements;

    @JsonProperty("can_show_in_cards")
    private Boolean canShowInCards;

    @JsonProperty("can_link_multiple")
    private Boolean canLinkMultiple;

    @JsonProperty("can_be_deleted")
    private Boolean canBeDeleted;

    @JsonProperty("sdk_widget_code")
    private String sdkWidgetCode;

    @JsonProperty("account_id")
    private Long accountId;

}

