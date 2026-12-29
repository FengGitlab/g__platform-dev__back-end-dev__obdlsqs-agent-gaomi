<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags"%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<div class="row search-form-default">
    <div class="col-md-12">
        <form method="get" class="form-inline form-validation form-search form-search-init control-label-sm"
            data-grid-search="#grid-lsqs-base-category-index">
            <div class="form-group">
                <div class="controls controls-clearfix">
                    <input type="text" name="search['CN_label']" class="form-control input-xlarge" placeholder="标题...">
                </div>
            </div>
            <div class="form-group search-group-btn">
                <button class="btn green" type="submmit">
                    <i class="m-icon-swapright m-icon-white"></i>&nbsp; 查&nbsp;询
                </button>
                <button class="btn default" type="reset">
                    <i class="fa fa-undo"></i>&nbsp; 重&nbsp;置
                </button>
            </div>
        </form>
    </div>
</div>
<div class="row">
    <div class="col-md-12">
        <table id="grid-lsqs-base-category-index"></table>
    </div>
</div>

<script type="text/javascript">
    $(function() {
        $("#grid-lsqs-base-category-index").data("gridOptions", {
            url : WEB_ROOT + '/admin/lsqs/base-category/list',
            colModel : [ {
                label : '流水号',
                name : 'id',
                hidden : true
            }, {
                label : '标题',
                name : 'label',
                width : 150,
                align : 'center',
                editable: true
            }, {
                label: '位置',
                index: 'position.id',
                name: 'positionId',
                editable: true,
                formatter: 'select',
                searchoptions: {
                    valueJsonString: '<tags:json value="${positions}"/>',
                },
                align: 'center',
                width: 100
            }, {
                label : '排序号',
                name : 'sort',
                width : 50,
                editable: true,
                align: 'center',
                formatter(value) {
                    if (!value || parseFloat(value) === 0) {
                        return 0
                    } else {
                        return value
                    }
                }
            }, {
                label : '禁用标识',
                name : 'disabled',
                formatter : 'checkbox',
                editable: true
            } ],
            postData: {
               "search['FETCH_parent']" : "LEFT"
            },
            multiselect: true,
            subGrid: true,
            gridDnD: true,
            subGridRowExpanded: function (subgrid_id, row_id) {
                Grid.initRecursiveSubGrid(subgrid_id, row_id, "parent.id");
            },
            editurl : WEB_ROOT + '/admin/lsqs/base-category/edit',
            editrulesurl : WEB_ROOT + '/admin/util/validate?clazz=${clazz}',
            delurl : WEB_ROOT + '/admin/lsqs/base-category/delete'
        });
    });
</script>
</body>
</html>
