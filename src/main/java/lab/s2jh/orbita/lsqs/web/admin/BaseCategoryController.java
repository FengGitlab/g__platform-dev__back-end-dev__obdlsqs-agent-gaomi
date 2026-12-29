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
import lab.s2jh.orbita.lsqs.entity.BaseCategory;
import lab.s2jh.orbita.lsqs.entity.Position;
import lab.s2jh.orbita.lsqs.service.BaseCategoryService;
import lab.s2jh.orbita.lsqs.service.PositionService;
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

@MetaData("绿水青山:底图管理:底图分类管理")
@Controller
@RequestMapping(value = "/admin/lsqs/base-category")
public class BaseCategoryController extends BaseController<BaseCategory, Long> {

    @Autowired
    private BaseCategoryService baseCategoryService;

    @Autowired
    private PositionService positionService;

    @Override
    protected BaseService<BaseCategory, Long> getEntityService() {
        return baseCategoryService;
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

    @MenuData("绿水青山:底图管理:底图分类")
    @RequiresPermissions("绿水青山:底图管理:底图分类")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        List<Position> positions = positionService.findAll();
        Map<Long, String> positionMap = new LinkedHashMap<>();
        positions.forEach(p -> positionMap.put(p.getId(), p.getName()));
        model.addAttribute("positions", positionMap);
        return "admin/lsqs/baseCategory-index";
    }

    @RequiresPermissions("绿水青山:底图管理:底图分类")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<BaseCategory> findByPage(HttpServletRequest request) {
        return super.findByPage(BaseCategory.class, request);
    }

    @RequestMapping(value = "/edit-tabs", method = RequestMethod.GET)
    public String editTabs(HttpServletRequest request) {
        return "admin/lsqs/baseCategory-inputTabs";
    }

    @RequiresPermissions("绿水青山:底图管理:底图分类")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(Model model) {
        return "admin/lsqs/baseCategory-inputBasic";
    }

    @RequiresPermissions("绿水青山:底图管理:底图分类")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(@ModelAttribute("entity") BaseCategory entity, Model model, @RequestParam(required = false) Long positionId) {
        if (positionId != null) {
            entity.setPosition(positionService.findOne(positionId));
        }

        entity = getEntityService().save(entity);
        saveChidren(entity);

        Map<String, Object> result = Maps.newHashMap();
        result.put("id", entity.getId());
        return OperationResult.buildSuccessResult("数据保存处理完成", result);
    }

    private void saveChidren(BaseCategory entity) {
        if (CollectionUtils.isEmpty(entity.getChildren())) {
            return;
        }

        for (BaseCategory child : entity.getChildren()) {
            child.setPosition(entity.getPosition());
            child = getEntityService().save(child);
            saveChidren(child);
        }
    }

    @RequiresPermissions("绿水青山:底图管理:底图分类")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }
}