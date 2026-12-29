package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.List;

@MetaData("专题分类")
@Getter
@Setter
@Entity
@Table(name = "lsqs_theme_category")
public class ThemeCategory extends BaseNativeEntity {

    @MetaData(value = "标题", comments = "")
    @JsonView({JsonViews.Public.class})
    @Column(nullable = false, length = 64)
    private String label;

    @MetaData(value = "排序号", comments = "")
    @JsonView({JsonViews.Public.class})
    private Double sort = 0.0;

    @MetaData(value = "父节点")
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "parent_id")
    private ThemeCategory parent;

    @MetaData(value = "子节点集合")
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @OrderBy("sort asc")
    @JsonIgnore
    private List<ThemeCategory> children;

    @MetaData(value = "图层位置", comments = "")
    @JsonView({JsonViews.Public.class})
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "position_id")
    private Position position;

    @Transient
    private Long positionId;

    @Transient
    public Long getPositionId() {
        if (this.getPosition() != null) {
            return this.getPosition().getId();
        } else {
            return null;
        }
    }

    @MetaData("禁用标识")
    @JsonView({JsonViews.Admin.class})
    private Boolean disabled = false;

}
