package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@MetaData("GeoServer")
@Getter
@Setter
@Entity
@Table(name = "lsqs_geoserver")
public class GeoServer extends BaseNativeEntity {

    @MetaData(value = "GeoServer名称", comments = "")
    @JsonView(JsonViews.Public.class)
    @Column(unique = true, nullable = false)
    private String name;

    @MetaData(value = "URL", comments = "")
    @JsonView(JsonViews.Public.class)
    @Column(unique = true, nullable = false)
    private String url;

}
