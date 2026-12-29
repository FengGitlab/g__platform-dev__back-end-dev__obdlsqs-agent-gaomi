package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@MetaData("底图")
@Getter
@Setter
@Entity
@Table(name = "lsqs_base_image")
public class BaseImage extends BaseNativeEntity {

    @MetaData(value = "排序", comments = "")
    @JsonView({JsonViews.Admin.class})
    private Double sort = 0.0;

    @MetaData(value = "GeoServer图层", comments = "")
    @JsonView({JsonViews.Public.class})
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "layer_id")
    private GeoLayer geoLayer;

    @MetaData(value = "图层分类", comments = "")
    @JsonView({JsonViews.Admin.class})
    @ManyToOne(cascade = CascadeType.DETACH, fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private BaseCategory baseCategory;

    @MetaData("禁用标识")
    @JsonView({JsonViews.Admin.class})
    private Boolean disabled = false;

    @JsonView({JsonViews.Admin.class})
    @Transient
    private Long geoServerId;

}
