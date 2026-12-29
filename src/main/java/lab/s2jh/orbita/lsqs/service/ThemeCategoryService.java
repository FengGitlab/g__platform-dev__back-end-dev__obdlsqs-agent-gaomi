package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.orbita.lsqs.dao.ThemeCategoryDao;
import lab.s2jh.orbita.lsqs.entity.Position;
import lab.s2jh.orbita.lsqs.entity.ThemeCategory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ThemeCategoryService extends BaseService<ThemeCategory, Long> {

    @Autowired
    private ThemeCategoryDao themeCategoryDao;

    @Override
    protected ThemeCategoryDao getEntityDao() {
        return themeCategoryDao;
    }

    public OptionTree getOptionTree() {
        List<ThemeCategory> themeCategories = getEntityDao().findAllByParentIsNullOrderBySortAsc();
        OptionTree root = new OptionTree("root", null);
        buildOptionTree(themeCategories, root);
        return root;
    }

    public OptionTree getEnabledOptionTree(Position position) {
        List<ThemeCategory> themeCategories = getEntityDao().findAllByParentIsNullAndPositionOrderBySortAsc(position);
        OptionTree root = new OptionTree("root", null);
        buildEnabledOptionTree(themeCategories, root);
        return root;
    }

    private void buildOptionTree(List<ThemeCategory> themeCategories, OptionTree root) {
        for (ThemeCategory themeCatagory : themeCategories) {
            Map<String, Object> props = new HashMap<>();
            OptionTree newRoot = root.child(themeCatagory.getLabel() + "(" + themeCatagory.getPosition().getName() + ")", themeCatagory.getId(), props);
            if (CollectionUtils.isNotEmpty(themeCatagory.getChildren())) {
                buildOptionTree(themeCatagory.getChildren(), newRoot);
            }
        }
    }

    private void buildEnabledOptionTree(List<ThemeCategory> themeCategories, OptionTree root) {
        for (ThemeCategory themeCatagory : themeCategories) {
            if (themeCatagory.getDisabled()) {
                continue;
            }
            Map<String, Object> props = new HashMap<>();
            OptionTree newRoot = root.child(themeCatagory.getLabel(), themeCatagory.getId(), props);
            if (CollectionUtils.isNotEmpty(themeCatagory.getChildren())) {
                buildEnabledOptionTree(themeCatagory.getChildren(), newRoot);
            }
        }
    }

    public List<ThemeCategory> findAll() {
        return getEntityDao().findAll();
    }

    public ThemeCategory saveWithId(ThemeCategory themeCategory) {
        return getEntityDao().save(themeCategory);
    }

}
