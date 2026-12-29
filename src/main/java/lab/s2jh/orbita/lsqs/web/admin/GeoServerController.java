package lab.s2jh.orbita.lsqs.web.admin;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.GeoServer;
import lab.s2jh.orbita.lsqs.service.GeoServerService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@MetaData("GeoServer管理")
@Controller
@RequestMapping(value = "/admin/lsqs/geo-server")
public class GeoServerController extends BaseController<GeoServer, Long> {

    @Autowired
    private GeoServerService geoServerService;

    @Override
    protected BaseService<GeoServer, Long> getEntityService() {
        return geoServerService;
    }
    
    @ModelAttribute
    public void prepareModel(HttpServletRequest request, Model model, @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }
    
    @MenuData("绿水青山:基础信息管理:GeoServer")
    @RequiresPermissions("绿水青山:基础信息管理:GeoServer")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/geoServer-index";
    }   
    
    @RequiresPermissions("绿水青山:基础信息管理:GeoServer")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<GeoServer> findByPage(HttpServletRequest request) {
        return super.findByPage(GeoServer.class, request);
    }
    
    @RequestMapping(value = "/edit-tabs", method = RequestMethod.GET)
    public String editTabs(HttpServletRequest request) {
        return "admin/lsqs/geoServer-inputTabs";
    }

    @RequiresPermissions("绿水青山:基础信息管理:GeoServer")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(Model model) {
        return "admin/lsqs/geoServer-inputBasic";
    }

    @RequiresPermissions("绿水青山:基础信息管理:GeoServer")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(@ModelAttribute("entity") GeoServer entity, Model model) {
        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:基础信息管理:GeoServer")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }
}