package com.example.shop.dto.vo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 通用分页视图
 */
@Data
public class PageVO<T> {

    /** 当前页数据 */
    private List<T> list;
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private long current;
    /** 每页大小 */
    private long size;

    public static <T> PageVO<T> of(Page<T> page) {
        PageVO<T> vo = new PageVO<>();
        vo.setList(page.getRecords());
        vo.setTotal(page.getTotal());
        vo.setCurrent(page.getCurrent());
        vo.setSize(page.getSize());
        return vo;
    }

    /** 分页对象转换 */
    public static <S, T> PageVO<T> of(Page<S> page, Function<S, T> converter) {
        PageVO<T> vo = new PageVO<>();
        vo.setList(page.getRecords().stream().map(converter).collect(Collectors.toList()));
        vo.setTotal(page.getTotal());
        vo.setCurrent(page.getCurrent());
        vo.setSize(page.getSize());
        return vo;
    }
}
