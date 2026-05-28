package org.jeecg.b2b.catalog.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalog;
import org.jeecg.b2b.catalog.vo.CatalogAddVO;
import org.jeecg.b2b.catalog.vo.CatalogAdminVO;
import org.jeecg.b2b.catalog.vo.CatalogStoreVO;

public interface ICmB2bPlatformCatalogService extends IService<CmB2bPlatformCatalog> {

    String add(CatalogAddVO vo);

    void edit(CatalogAddVO vo);

    void shelf(String id, Integer status, String remark);

    IPage<CatalogStoreVO> listForStore(CmB2bPlatformCatalog query, Page<CmB2bPlatformCatalog> page);

    CatalogStoreVO detailForStore(String id);

    IPage<CatalogAdminVO> listForAdmin(CmB2bPlatformCatalog query, Page<CmB2bPlatformCatalog> page);
}
