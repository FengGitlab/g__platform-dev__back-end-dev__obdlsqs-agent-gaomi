package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.Position;
import lab.s2jh.orbita.lsqs.service.PositionService;
import lab.s2jh.orbita.lsqs.service.ThematicImageService;
import lab.s2jh.orbita.lsqs.service.ThemeCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("thematic-image")
public class ThematicImageRestController {

    @Autowired
    private ThematicImageService thematicImageService;

    @Autowired
    private ThemeCategoryService themeCategoryService;

    @Autowired
    private PositionService positionService;

    @JsonView({JsonViews.Public.class})
    @GetMapping("menu")
    public OperationResult menu(@RequestParam Long positionId) {
        Position position = positionService.findEnabledOne(positionId);
        if (position == null) {
            return OperationResult.buildFailureResult("找不到该位置");
        }
        return OperationResult.buildSuccessResult(
                OptionTree.getChildrenJson(themeCategoryService.getEnabledOptionTree(position))
        );
    }

    @JsonView({JsonViews.Public.class})
    @GetMapping
    public OperationResult get(@RequestParam("categoryId") Long categoryId) {
        return OperationResult.buildSuccessResult(
                thematicImageService.findAllByCategoryId(categoryId)
        );
    }

}
