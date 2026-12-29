package lab.s2jh.orbita.lsqs.web.admin;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.BaseCategory;
import lab.s2jh.orbita.lsqs.entity.BaseImage;
import lab.s2jh.orbita.lsqs.entity.GeoServer;
import lab.s2jh.orbita.lsqs.service.BaseCategoryService;
import lab.s2jh.orbita.lsqs.service.BaseImageService;
import lab.s2jh.orbita.lsqs.service.GeoServerService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@MetaData("绿水青山:底图管理:底图管理")
@Controller
@RequestMapping(value = "/admin/lsqs/base-image")
public class BaseImageController extends BaseController<BaseImage, Long> {

    @Autowired
    private BaseImageService baseImageService;

    @Autowired
    private BaseCategoryService baseCategoryService;

    @Autowired
    private GeoServerService geoServerService;

    @Override
    protected BaseImageService getEntityService() {
        return baseImageService;
    }

    @ModelAttribute
    public void prepareModel(HttpServletRequest request, Model model, @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }

    @MenuData("绿水青山:底图管理:底图")
    @RequiresPermissions("绿水青山:底图管理:底图")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/baseImage-index";
    }

    @RequiresPermissions("绿水青山:底图管理:底图")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<BaseImage> findByPage(HttpServletRequest request) {
        return super.findByPage(BaseImage.class, request);
    }

    @RequestMapping(value = "/edit-tabs", method = RequestMethod.GET)
    public String editTabs(HttpServletRequest request) {
        return "admin/lsqs/baseImage-inputTabs";
    }

    @RequiresPermissions("绿水青山:底图管理:底图")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(@ModelAttribute("entity") BaseImage entity, Model model) {
        if (entity.getGeoLayer() != null && entity.getGeoLayer().getGeoServer() != null) {
            entity.setGeoServerId(entity.getGeoLayer().getGeoServer().getId());
        }

        model.addAttribute("geoServers", geoServerService.findAll());
        model.addAttribute("baseCategories", JSONObject.toJSONString(OptionTree.getChildrenJson(baseCategoryService.getOptionTree())));
        return "admin/lsqs/baseImage-inputBasic";
    }

    @RequiresPermissions("绿水青山:底图管理:底图")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(
            @ModelAttribute("entity") BaseImage entity,
            @RequestParam(required = false) Long categoryId
    ) {
        if (categoryId != null) {
            BaseCategory baseCategory = baseCategoryService.findOne(categoryId);
            entity.setBaseCategory(baseCategory);
        } else {
            entity.setBaseCategory(null);
        }

        if (entity.getGeoServerId() != null && entity.getGeoLayer() != null) {
            GeoServer geoServer = geoServerService.findOne(entity.getGeoServerId());
            entity.getGeoLayer().setGeoServer(geoServer);
        } else if (entity.getGeoLayer() != null) {
            entity.getGeoLayer().setGeoServer(null);
        }

        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:底图管理:底图")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }
}