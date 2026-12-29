package lab.s2jh.core.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.*;

@Getter
@Setter
public class OptionTree implements Serializable {

    private static final long serialVersionUID = 6395057422746443829L;

    private String label;

    private Object value;

    private Map<String, Object> props;

    private LinkedHashSet<OptionTree> children;

    public OptionTree(String label, Object value) {
        this.label = label;
        this.value = value;
    }

    public OptionTree child(String label, Object value, Map<String, Object> props) {
        if (EmptyUtil.isEmpty(label)) {
            return null;
        }
        OptionTree child = null;
        if (EmptyUtil.isNotEmpty(children)) {
            Optional<OptionTree> optional = children.parallelStream().filter(c -> c.getLabel().equals(label)).findAny();
            if (optional.isPresent()) {
                child = optional.get();
            }
        }
        if (child == null) {
            if (EmptyUtil.isEmpty(children)) {
                children = Sets.newLinkedHashSet();
            }
            child = new OptionTree(label, value);
            children.add(child);
        }
        child.setProps(props);
        return child;
    }

    public static List<Map<String, Object>> getChildrenJson(OptionTree tree) {
        Set<OptionTree> children = tree.getChildren();
        if (EmptyUtil.isEmpty(children)) {
            return null;
        }

        List<Map<String, Object>> childList = Lists.newArrayList();
        for (OptionTree child : children) {
            Map<String, Object> childMap = Maps.newLinkedHashMap();
            childMap.put("label", child.getLabel());
            if (child.getValue() != null) {
                childMap.put("value", child.getValue());
            }
            childMap.put("props", child.getProps());
            List<Map<String, Object>> childChildrenJson = getChildrenJson(child);
            if (EmptyUtil.isNotEmpty(childChildrenJson)) {
                childMap.put("children", childChildrenJson);
            }
            childList.add(childMap);
        }

        return childList;
    }

}
