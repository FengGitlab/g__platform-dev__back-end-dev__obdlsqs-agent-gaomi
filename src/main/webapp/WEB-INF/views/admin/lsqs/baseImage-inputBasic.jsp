<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<form:form class="form-horizontal form-bordered form-label-stripped form-validation"
           action="${ctx}/admin/lsqs/base-image/edit" method="post" modelAttribute="entity"
           data-editrulesurl="${ctx}/admin/util/validate?clazz=${clazz}">
    <form:hidden path="id"/>
    <form:hidden path="version"/>
    <div class="form-actions">
        <button class="btn blue" type="submit" data-grid-reload="#grid-lsqs-base-image-index">
            <i class="fa fa-check"></i> 保存
        </button>
        <button class="btn green" type="submit" data-grid-reload="#grid-lsqs-base-image-index"
                data-post-dismiss="modal">保存并关闭
        </button>
        <button class="btn default" type="button" data-dismiss="modal">取消</button>
    </div>
    <div class="form-body">
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">分类</label>
                    <div class="controls">
                        <div class="dropdown" id="category-dropdown">
                            <input type="hidden" id="category-id" name="categoryId" class="form-control"
                                   value="${entity.baseCategory.id}"/>
                            <button class="form-control dropdown-toggle" data-toggle="dropdown"
                                    style="width: 100%; text-align: left; background-color: #fff;">
                                <span id="category-name">
                                        ${entity.baseCategory.label != null ? entity.baseCategory.label : "请输入"}
                                </span>
                                <span class="caret" style="float: right; margin-top: 8px"></span>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">排序</label>
                    <div class="controls">
                        <form:input path="sort" class="form-control"/>
                    </div>
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">GeoServer</label>
                    <div class="controls">
                        <form:select path="geoServerId" class="form-control" items="${geoServers}"
                                     itemLabel="name" itemValue="id"/>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">工作区:图层</label>
                    <div class="controls">
                        <input id="workspace-layer-input" class="form-control"
                               value="${entity.geoLayer.workspace}${entity.geoLayer.workspace != null ? ":" : ""}${entity.geoLayer.layerName}"/>
                        <form:hidden id="workspace-form" path="geoLayer.workspace" class="form-control"/>
                        <form:hidden id="layer-form" path="geoLayer.layerName" class="form-control"/>
                    </div>
                </div>
            </div>
        </div>

        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">禁用标识</label>
                    <div class="controls">
                        <form:radiobuttons path="disabled" items="${applicationScope.cons.booleanLabelMap}"/>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="form-actions right">
        <button class="btn blue" type="submit" data-grid-reload="#grid-lsqs-base-image-index">
            <i class="fa fa-check"></i> 保存
        </button>
        <button class="btn green" type="submit" data-grid-reload="#grid-lsqs-base-image-index"
                data-post-dismiss="modal">保存并关闭
        </button>
        <button class="btn default" type="button" data-dismiss="modal">取消</button>
    </div>

    <script type="application/javascript">
        function buildCategoryHtml(arr) {
            let html = `<ul class="dropdown-menu">`;
            for (let item of arr) {
                if (item.children && item.children.length > 0) {
                    html += `<li class="dropdown-submenu" style="cursor: pointer"><a style="padding-right: 1rem">${"${item.label}"}</a>`;
                    html += buildCategoryHtml(item.children);
                    html += `</li>`
                } else {
                    html += `<li style="cursor: pointer"><a style="padding-right: 1rem" class="category-leaf" value="${"${item.value}"}">${"${item.label}"}</a></li>`;
                }
            }
            html += `</ul>`;
            return html;
        }

        function buildCategory() {
            var optionTree = ${baseCategories};
            optionTree.unshift({label: "无", value: "", children: ""});
            $("#category-dropdown").append(buildCategoryHtml(optionTree));
        }

        buildCategory();

        $(".category-leaf").click(function () {
            let value = $(this).attr("value");
            let label = $(this).html();
            $("#category-name").html(label);
            $("#category-id").val(value);
        });

        $("#workspace-layer-input").on("input", function () {
            let value = $(this).val();
            let $workspace = $("#workspace-form");
            let $layer = $("#layer-form");

            if (value.indexOf(":") > 0 && value.indexOf(":") < value.length - 1) {
                let parts = value.split(":");
                $workspace.val(parts[0].trim());
                $layer.val(parts[1].trim());
            } else {
                $workspace.val("");
                $layer.val(value.trim());
            }
        });
    </script>
</form:form>
</body>
</html>