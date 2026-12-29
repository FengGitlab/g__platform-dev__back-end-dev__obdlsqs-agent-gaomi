package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;

@MetaData("图层位置")
@Getter
@Setter
@Entity
@Table(name = "lsqs_position")
public class Position extends BaseNativeEntity {

    @MetaData(value = "位置名称", comments = "")
    @JsonView(JsonViews.Public.class)
    @Column(unique = true, nullable = false)
    private String name;

    @MetaData(value = "x", comments = "")
    @JsonView(JsonViews.Public.class)
    private Double x;

    @MetaData(value = "y", comments = "")
    @JsonView(JsonViews.Public.class)
    private Double y;

    @MetaData("禁用标识")
    @JsonView({JsonViews.Admin.class})
    private Boolean disabled = false;

    @MetaData(value = "边框图层", comments = "")
    @JsonView({JsonViews.Public.class})
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "border_id")
    private GeoLayer borderLayer;

    @MetaData(value = "遮盖图层", comments = "")
    @JsonView({JsonViews.Public.class})
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "cover_id")
    private GeoLayer coverLayer;

    @JsonView({JsonViews.Public.class})
    @Transient
    public String getBorderLayerStr() {
        if (this.borderLayer != null && StringUtils.isNotBlank(this.borderLayer.getLayerName())) {
            if (StringUtils.isNotBlank(this.borderLayer.getWorkspace())) {
                return this.borderLayer.getWorkspace() + ":" + this.borderLayer.getLayerName();
            } else {
                return this.borderLayer.getLayerName();
            }
        } else {
            return null;
        }
    }

    @Transient
    public void setBorderLayerStr(String borderLayerStr) {
        GeoLayer geoLayer = new GeoLayer();
        if (borderLayerStr.contains(":")) {
            geoLayer.setWorkspace(borderLayerStr.split(":")[0].trim());
            geoLayer.setLayerName(borderLayerStr.split(":")[1].trim());
        } else {
            geoLayer.setLayerName(borderLayerStr);
        }
        this.borderLayer = geoLayer;
    }

    @JsonView({JsonViews.Public.class})
    @Transient
    public String getCoverLayerStr() {
        if (this.coverLayer != null && StringUtils.isNotBlank(this.coverLayer.getLayerName())) {
            if (StringUtils.isNotBlank(this.coverLayer.getWorkspace())) {
                return this.coverLayer.getWorkspace() + ":" + this.coverLayer.getLayerName();
            } else {
                return this.coverLayer.getLayerName();
            }
        } else {
            return null;
        }
    }

    @Transient
    public void setCoverLayerStr(String coverLayerStr) {
        GeoLayer geoLayer = new GeoLayer();
        if (coverLayerStr.contains(":")) {
            geoLayer.setWorkspace(coverLayerStr.split(":")[0].trim());
            geoLayer.setLayerName(coverLayerStr.split(":")[1].trim());
        } else {
            geoLayer.setLayerName(coverLayerStr);
        }
        this.coverLayer = geoLayer;
    }

}
