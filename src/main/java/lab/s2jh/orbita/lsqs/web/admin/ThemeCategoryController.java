package lab.s2jh.orbita.lsqs.web.admin;

import com.fasterxml.jackson.annotation.JsonView;
import com.google.common.collect.Maps;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.pagination.GroupPropertyFilter;
import lab.s2jh.core.pagination.PropertyFilter;
import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.Position;
import lab.s2jh.orbita.lsqs.entity.ThemeCategory;
import lab.s2jh.orbita.lsqs.service.PositionService;
import lab.s2jh.orbita.lsqs.service.ThemeCategoryService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@MetaData("绿水青山:专题图管理:专题分类管理")
@Controller
@RequestMapping(value = "/admin/lsqs/theme-category")
public class ThemeCategoryController extends BaseController<ThemeCategory, Long> {

    @Autowired
    private ThemeCategoryService themeCategoryService;

    @Autowired
    private PositionService positionService;

    @Override
    protected BaseService<ThemeCategory, Long> getEntityService() {
        return themeCategoryService;
    }
    
    @ModelAttribute
    public void prepareModel(HttpServletRequest request, Model model, @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }

    @Override
    protected void appendFilterProperty(GroupPropertyFilter groupPropertyFilter) {
        if (groupPropertyFilter.isEmptySearch()) {
            groupPropertyFilter.forceAnd(new PropertyFilter(PropertyFilter.MatchType.NU, "parent", true));
        }
        super.appendFilterProperty(groupPropertyFilter);
    }
    
    @MenuData("绿水青山:专题图管理:专题分类")
    @RequiresPermissions("绿水青山:专题图管理:专题分类")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        List<Position> positions = positionService.findAll();
        Map<Long, String> positionMap = new LinkedHashMap<>();
        positions.forEach(p -> positionMap.put(p.getId(), p.getName()));
        model.addAttribute("positions", positionMap);
        return "admin/lsqs/themeCategory-index";
    }   
    
    @RequiresPermissions("绿水青山:专题图管理:专题分类")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<ThemeCategory> findByPage(HttpServletRequest request) {
        return super.findByPage(ThemeCategory.class, request);
    }
    
    @RequestMapping(value = "/edit-tabs", method = RequestMethod.GET)
    public String editTabs(HttpServletRequest request) {
        return "admin/lsqs/themeCategory-inputTabs";
    }

    @RequiresPermissions("绿水青山:专题图管理:专题分类")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(Model model) {
        return "admin/lsqs/themeCategory-inputBasic";
    }

    @RequiresPermissions("绿水青山:专题图管理:专题分类")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(@ModelAttribute("entity") ThemeCategory entity, Model model, @RequestParam(required = false) Long positionId) {
        if (positionId != null) {
            entity.setPosition(positionService.findOne(positionId));
        }

        entity = getEntityService().save(entity);
        saveChidren(entity);

        Map<String, Object> result = Maps.newHashMap();
        result.put("id", entity.getId());
        return OperationResult.buildSuccessResult("数据保存处理完成", result);
    }

    private void saveChidren(ThemeCategory entity) {
        if (CollectionUtils.isEmpty(entity.getChildren())) {
            return;
        }

        for (ThemeCategory child : entity.getChildren()) {
            child.setPosition(entity.getPosition());
            child = getEntityService().save(child);
            saveChidren(child);
        }
    }

    @RequiresPermissions("绿水青山:专题图管理:专题分类")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }
}