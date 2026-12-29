package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("position")
public class PositionRestController {

    @Autowired
    private PositionService positionService;

    @GetMapping
    @JsonView(JsonViews.Public.class)
    public OperationResult get(@RequestParam(required = false) Long id) {
        if (id != null) {
            return OperationResult.buildSuccessResult(positionService.findEnabledOne(id));
        } else {
            return OperationResult.buildSuccessResult(positionService.findAllEnabled());
        }
    }
    
}
