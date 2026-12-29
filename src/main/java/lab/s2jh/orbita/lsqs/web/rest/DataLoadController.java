package lab.s2jh.orbita.lsqs.web.rest;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lab.s2jh.orbita.lsqs.entity.*;
import lab.s2jh.orbita.lsqs.service.GeoServerService;
import lab.s2jh.orbita.lsqs.service.PositionService;
import lab.s2jh.orbita.lsqs.service.ThematicImageService;
import lab.s2jh.orbita.lsqs.service.ThemeCategoryService;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("data/load")
public class DataLoadController {

    @Autowired
    private PositionService positionService;

    @Autowired
    private ThemeCategoryService themeCategoryService;

    @Autowired
    private ThematicImageService thematicImageService;

    @Autowired
    private GeoServerService geoServerService;

    private Connection connect(String url) {
        return Jsoup.connect(url).ignoreContentType(true);
    }

    @GetMapping("empty")
    public void empty() {
        thematicImageService.findAll().forEach(image -> {
            if (image.getGeoLayer().getGeoServer() == null) {
                System.err.println(image.getThemeCategory().getLabel() + ": " + image.getPhase());
            }
        });
    }

    @GetMapping("geoserver")
    public void geoserver() {
        GeoServer cas = new GeoServer();
        cas.setName("CAS");
        cas.setUrl("https://cas.obtdata.com/");
        geoServerService.save(cas);

        GeoServer gs = new GeoServer();
        gs.setName("GS");
        gs.setUrl("https://gs.obtdata.com/geoserver/");
        geoServerService.save(gs);
    }

    @GetMapping("position")
    public void position() {
        Position shanghai = new Position();
        shanghai.setName("上海");
        shanghai.setX(121.46843);
        shanghai.setY(31.22767081);
        positionService.save(shanghai);

        Position zhuhai = new Position();
        zhuhai.setName("珠海");
        zhuhai.setX(113.41726);
        zhuhai.setY(22.1525045);
        positionService.save(zhuhai);

        Position gaomi = new Position();
        gaomi.setName("高密");
        gaomi.setX(119.70015);
        gaomi.setY(36.23795);
        positionService.save(gaomi);
    }

    @GetMapping("zhuhai")
    public void zhuhaiLsqs() throws IOException {
        fetchZhuhai();
    }

    @GetMapping("shanghai")
    public void shanghaiLsqs() throws IOException {
        fetchShanghai();
    }

    @GetMapping("gaomi")
    public void gaomi() throws IOException {
        fetchGaomi();
    }

    private void fetchZhuhai() throws IOException {
        String menuResp = connect("https://obdweb.obtdata.com/obdlsqs/layer-category/menu").data("ACCESS-TOKEN", "250887a1-e9fd-420a-b350-6aecf2ce0c95").execute().body();
        JSONObject menuRespObj = JSONObject.parseObject(menuResp);
        JSONArray menuArr = menuRespObj.getJSONArray("data");
        loadZhuhai(null, menuArr);
    }

    private void loadZhuhai(ThemeCategory parent, JSONArray menuArr) throws IOException {
        Position position = positionService.findAll().parallelStream().filter(p -> p.getName().equals("珠海")).findAny().orElse(null);

        for (int i = 0; i < menuArr.size(); i++) {
            JSONObject menuObj = menuArr.getJSONObject(i);

            ThemeCategory themeCategory = new ThemeCategory();
            themeCategory.setParent(parent);
            themeCategory.setLabel(menuObj.getString("label"));
            themeCategory.setPosition(position);
            themeCategory.setSort((double) i);
            themeCategory = themeCategoryService.save(themeCategory);

            if (menuObj.containsKey("children")) {
                loadZhuhai(themeCategory, menuObj.getJSONArray("children"));
            }

            List<ThematicImage> thematicImages = fetchZhuhaiImage(themeCategory, menuObj.getLong("value"));
            thematicImageService.save(thematicImages);
        }
    }

    private List<ThematicImage> fetchZhuhaiImage(ThemeCategory themeCategory, Long categoryId) throws IOException {
        String imageResp = connect("https://obdweb.obtdata.com/obdlsqs/stored-image")
                .data("ACCESS-TOKEN", "250887a1-e9fd-420a-b350-6aecf2ce0c95")
                .data("categoryId", String.valueOf(categoryId))
                .execute()
                .body();
        JSONObject imageRespObj = JSONObject.parseObject(imageResp);
        JSONArray imageArr = imageRespObj.getJSONArray("data");
        List<ThematicImage> thematicImages = new ArrayList<>();
        for (int i = 0; i < imageArr.size(); i++) {
            ThematicImage thematicImage = new ThematicImage();

            JSONObject imageObj = imageArr.getJSONObject(i);
            thematicImage.setThemeCategory(themeCategory);
            thematicImage.setReportFile("https://obdweb.obtdata.com/obdlsqs/" + imageObj.getString("reportFile"));
            thematicImage.setLegendFile("https://obdweb.obtdata.com/obdlsqs/" + imageObj.getString("legendFile"));
            thematicImage.setSort((double) i);
            thematicImage.setPhase(imageObj.getString("phase"));

            JSONObject layerObj = imageObj.getJSONObject("geoLayer");
            GeoLayer geoLayer = new GeoLayer();
//            geoLayer.setGeoServerUrl(layerObj.getJSONObject("geoServerInfo").getString("url"));
            geoLayer.setGeoServer(geoServerService.findAll().parallelStream().filter(geoServer -> geoServer.getUrl().contains(layerObj.getJSONObject("geoServerInfo").getString("url"))).findAny().orElse(null));
            geoLayer.setDbfMappingStore(layerObj.getString("dbfMappingStore"));
            geoLayer.setWorkspace(layerObj.getString("workspace"));
            geoLayer.setLayerName(layerObj.getString("layerName"));

            thematicImage.setGeoLayer(geoLayer);

            thematicImages.add(thematicImage);
        }
        return thematicImages;
    }

    private void fetchShanghai() throws IOException {
        String menuResp = connect("https://api.obtdata.com/obdlsqs-agent/thematic-image/menu?positionId=1").execute().body();
        JSONObject menuRespObj = JSONObject.parseObject(menuResp);
        JSONArray menuArr = menuRespObj.getJSONArray("data");
        loadShanghai(null, menuArr);
    }

    private void loadShanghai(ThemeCategory parent, JSONArray menuArr) throws IOException {
        Position position = positionService.findAll().parallelStream().filter(p -> p.getName().equals("上海")).findAny().orElse(null);

        for (int i = 0; i < menuArr.size(); i++) {
            JSONObject menuObj = menuArr.getJSONObject(i);

            ThemeCategory themeCategory = new ThemeCategory();
            themeCategory.setParent(parent);
            themeCategory.setLabel(menuObj.getString("label"));
            themeCategory.setPosition(position);
            themeCategory.setSort((double) i);
            themeCategory = themeCategoryService.save(themeCategory);

            if (menuObj.containsKey("children")) {
                loadShanghai(themeCategory, menuObj.getJSONArray("children"));
            }

            List<ThematicImage> thematicImages = fetchShanghaiImage(themeCategory, menuObj.getLong("value"));
            thematicImageService.save(thematicImages);
        }
    }

    private List<ThematicImage> fetchShanghaiImage(ThemeCategory themeCategory, Long categoryId) throws IOException {
        String imageResp = connect("https://api.obtdata.com/obdlsqs-agent/thematic-image")
                .data("categoryId", String.valueOf(categoryId))
                .execute()
                .body();
        JSONObject imageRespObj = JSONObject.parseObject(imageResp);
        JSONArray imageArr = imageRespObj.getJSONArray("data");
        List<ThematicImage> thematicImages = new ArrayList<>();
        for (int i = 0; i < imageArr.size(); i++) {
            ThematicImage thematicImage = new ThematicImage();

            JSONObject imageObj = imageArr.getJSONObject(i);
            thematicImage.setThemeCategory(themeCategory);
            thematicImage.setReportFile("https://api.obtdata.com/obdlsqs-agent/" + imageObj.getString("reportFile"));
            thematicImage.setLegendFile("https://api.obtdata.com/obdlsqs-agent/" + imageObj.getString("legendFile"));
            thematicImage.setSort((double) i);
            thematicImage.setPhase(imageObj.getString("phase"));

            JSONObject layerObj = imageObj.getJSONObject("geoLayer");
            GeoLayer geoLayer = new GeoLayer();
            geoLayer.setGeoServer(geoServerService.findAll().parallelStream().filter(geoServer -> geoServer.getUrl().contains("https://cas.obtdata.com")).findAny().orElse(null));

//            geoLayer.setGeoServerUrl("https://cas.obtdata.com/");
            geoLayer.setDbfMappingStore(layerObj.getString("dbfMappingStore"));
            geoLayer.setWorkspace(layerObj.getString("workspace"));
            geoLayer.setLayerName(layerObj.getString("layerName"));

            thematicImage.setGeoLayer(geoLayer);

            thematicImages.add(thematicImage);
        }
        return thematicImages;
    }

    private void fetchGaomi() throws IOException {
        String menuResp = connect("http://web17.obtdata.com/engrs/rest/gmMemu/list").cookie("JSESSIONID", "58A238B399A4085F5683B8391FC195DF").execute().body();
        JSONObject menuRespObj = JSONObject.parseObject(menuResp);
        JSONArray menuArr = menuRespObj.getJSONArray("data");
        loadGaomi(null, menuArr);
    }

    private void loadGaomi(ThemeCategory parent, JSONArray menuArr) throws IOException {
        Position position = positionService.findAll().parallelStream().filter(p -> p.getName().equals("高密")).findAny().orElse(null);

        for (int i = 0; i < menuArr.size(); i++) {
            JSONObject menuObj = menuArr.getJSONObject(i);

            ThemeCategory themeCategory = new ThemeCategory();
            themeCategory.setParent(parent);
            themeCategory.setLabel(menuObj.getString("name"));
            themeCategory.setPosition(position);
            themeCategory.setSort((double) i);
            themeCategory = themeCategoryService.save(themeCategory);

            if (menuObj.containsKey("childrenMenu")) {
                loadGaomi(themeCategory, menuObj.getJSONArray("childrenMenu"));
            }

            List<ThematicImage> thematicImages = fetchGaomiImage(themeCategory, menuObj.getLong("id"));
            thematicImageService.save(thematicImages);
        }
    }

    private List<ThematicImage> fetchGaomiImage(ThemeCategory themeCategory, Long categoryId) throws IOException {
        String imageResp = connect("http://web17.obtdata.com/engrs/rest/gmThematicImage/thematicImageList")
                .cookie("JSESSIONID", "58A238B399A4085F5683B8391FC195DF")
                .data("layerTypeId", String.valueOf(categoryId))
                .execute()
                .body();
        JSONObject imageRespObj = JSONObject.parseObject(imageResp);
        JSONArray imageArr = imageRespObj.getJSONArray("data");
        List<ThematicImage> thematicImages = new ArrayList<>();
        for (int i = 0; i < imageArr.size(); i++) {
            ThematicImage thematicImage = new ThematicImage();

            JSONObject imageObj = imageArr.getJSONObject(i);
            thematicImage.setThemeCategory(themeCategory);
            thematicImage.setReportFile("http://web17.obtdata.com/engrs/" + imageObj.getString("legend"));
            thematicImage.setSort((double) i);
            thematicImage.setPhase(imageObj.getString("phase"));

            JSONObject layerObj = imageObj.getJSONObject("gmGeolayer");
            GeoLayer geoLayer = new GeoLayer();
//            geoLayer.setGeoServerUrl(layerObj.getJSONObject("geoServerInfo").getString("url"));
            geoLayer.setGeoServer(geoServerService.findAll().parallelStream().filter(geoServer -> geoServer.getUrl().contains("https://cas.obtdata.com")).findAny().orElse(null));
            geoLayer.setWorkspace(layerObj.getString("workspace"));
            geoLayer.setLayerName(layerObj.getString("layerName"));

            thematicImage.setGeoLayer(geoLayer);

            thematicImages.add(thematicImage);
        }
        return thematicImages;
    }


}
