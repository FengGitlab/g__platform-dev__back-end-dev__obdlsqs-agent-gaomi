package lab.s2jh.orbita.lsqs.web.admin;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.GeoServer;
import lab.s2jh.orbita.lsqs.entity.ThematicImage;
import lab.s2jh.orbita.lsqs.entity.ThemeCategory;
import lab.s2jh.orbita.lsqs.service.GeoServerService;
import lab.s2jh.orbita.lsqs.service.ThematicImageService;
import lab.s2jh.orbita.lsqs.service.ThemeCategoryService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@MetaData("绿水青山:专题图管理:专题图管理")
@Controller
@RequestMapping(value = "/admin/lsqs/thematic-image")
public class ThematicImageController extends BaseController<ThematicImage, Long> {

    @Autowired
    private ThematicImageService thematicImageService;

    @Autowired
    private ThemeCategoryService themeCategoryService;

    @Autowired
    private GeoServerService geoServerService;

    @Override
    protected ThematicImageService getEntityService() {
        return thematicImageService;
    }

    @ModelAttribute
    public void prepareModel(HttpServletRequest request, Model model, @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }

    @MenuData("绿水青山:专题图管理:专题图")
    @RequiresPermissions("绿水青山:专题图管理:专题图")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/thematicImage-index";
    }

    @RequiresPermissions("绿水青山:专题图管理:专题图")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<ThematicImage> findByPage(HttpServletRequest request) {
        return super.findByPage(ThematicImage.class, request);
    }

    @RequestMapping(value = "/edit-tabs", method = RequestMethod.GET)
    public String editTabs(HttpServletRequest request) {
        return "admin/lsqs/thematicImage-inputTabs";
    }

    @RequiresPermissions("绿水青山:专题图管理:专题图")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(@ModelAttribute("entity") ThematicImage entity, Model model) {
        if (entity.getGeoLayer() != null && entity.getGeoLayer().getGeoServer() != null) {
            entity.setGeoServerId(entity.getGeoLayer().getGeoServer().getId());
        }

        model.addAttribute("geoServers", geoServerService.findAll());
        model.addAttribute("themeCategories", JSONObject.toJSONString(OptionTree.getChildrenJson(themeCategoryService.getOptionTree())));
        return "admin/lsqs/thematicImage-inputBasic";
    }

    @RequiresPermissions("绿水青山:专题图管理:专题图")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(
            @ModelAttribute("entity") ThematicImage entity,
            Model model,
            @RequestParam(required = false) Long categoryId
    ) {
        if (categoryId != null) {
            ThemeCategory themeCategory = themeCategoryService.findOne(categoryId);
            entity.setThemeCategory(themeCategory);
        } else {
            entity.setThemeCategory(null);
        }

        if (entity.getGeoServerId() != null && entity.getGeoLayer() != null) {
            GeoServer geoServer = geoServerService.findOne(entity.getGeoServerId());
            entity.getGeoLayer().setGeoServer(geoServer);
        } else if (entity.getGeoLayer() != null) {
            entity.getGeoLayer().setGeoServer(null);
        }
        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:专题图管理:专题图")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }
}