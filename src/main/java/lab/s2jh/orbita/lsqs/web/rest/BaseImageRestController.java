package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.Position;
import lab.s2jh.orbita.lsqs.service.BaseCategoryService;
import lab.s2jh.orbita.lsqs.service.BaseImageService;
import lab.s2jh.orbita.lsqs.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("base-image")
public class BaseImageRestController {

    @Autowired
    private BaseImageService baseImageService;

    @Autowired
    private BaseCategoryService baseCategoryService;

    @Autowired
    private PositionService positionService;

    @JsonView({JsonViews.Public.class})
    @GetMapping("menu")
    public OperationResult option(@RequestParam Long positionId) {
        Position position = positionService.findEnabledOne(positionId);
        if (position == null) {
            return OperationResult.buildFailureResult("找不到该位置");
        }
        return OperationResult.buildSuccessResult(
                OptionTree.getChildrenJson(baseCategoryService.getEnabledOptionTree(position))
        );
    }

    @JsonView({JsonViews.Public.class})
    @GetMapping
    public OperationResult get(@RequestParam("categoryId") Long categoryId) {
        return OperationResult.buildSuccessResult(
                baseImageService.findAllByCategoryId(categoryId)
        );
    }

}
