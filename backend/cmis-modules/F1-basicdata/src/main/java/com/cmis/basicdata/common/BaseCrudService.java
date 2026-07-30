package com.cmis.basicdata.common;

import com.cmis.common.api.ErrorCode;
import com.cmis.common.api.PageQuery;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.base.BaseEntity;
import com.cmis.common.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * F1 通用 CRUD 基类。
 * 子类只需提供 repository 与 实体类，无需重复写增删改查。
 */
public abstract class BaseCrudService<E extends BaseEntity, R extends JpaRepository<E, Long> & JpaSpecificationExecutor<E>> {

    protected abstract R repo();

    /** 单条详情 */
    public Result<E> get(Long id) {
        E e = repo().findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "记录不存在"));
        return Result.success(e);
    }

    /** 列表（全量，未分页） */
    public Result<List<E>> list() {
        return Result.success(repo().findAll());
    }

    /** 分页查询（自动按 deleted=0 过滤，可选 keyword 模糊匹配 code / name） */
    public Result<PageResult<E>> page(PageQuery q) {
        String keyword = q.getKeyword();
        Specification<E> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("deleted"), 0));
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                // 仅在实体存在 code / name 字段时拼接 LIKE
                List<Predicate> ors = new ArrayList<>();
                for (String f : new String[]{"code", "name"}) {
                    try {
                        ors.add(cb.like(root.get(f), like));
                    } catch (IllegalArgumentException ignore) {
                        // 实体无该字段，跳过
                    }
                }
                if (!ors.isEmpty()) {
                    ps.add(cb.or(ors.toArray(new Predicate[0])));
                }
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        int pageNum = Math.max(q.getPage() - 1, 0);
        int pageSize = Math.min(Math.max(q.getSize(), 1), 200);
        PageRequest pr = PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<E> p = repo().findAll(spec, pr);
        PageResult<E> pageResult = PageResult.<E>of(p);
        return Result.success(pageResult);
    }

    /** 新增 */
    @Transactional
    public Result<E> create(E e) {
        e.setId(null);
        e.setDeleted(0);
        return Result.success(repo().save(e));
    }

    /** 修改 */
    @Transactional
    public Result<E> update(Long id, E e) {
        E exist = repo().findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "记录不存在"));
        e.setId(id);
        e.setDeleted(exist.getDeleted());
        e.setCreateTime(exist.getCreateTime());
        return Result.success(repo().save(e));
    }

    /** 逻辑删除 */
    @Transactional
    public Result<Void> delete(Long id) {
        E exist = repo().findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "记录不存在"));
        exist.setDeleted(1);
        repo().save(exist);
        return Result.success();
    }
}