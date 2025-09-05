package org.jeecg.shop.service.impl;

import cn.hutool.db.DbRuntimeException;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.shop.entity.CmLiveOrders;
import org.jeecg.shop.entity.CmLiveOrdersServe;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.entity.ServeProviderSync;
import org.jeecg.shop.enums.OrderStatusEnum;
import org.jeecg.shop.enums.ServeStatusEnum;
import org.jeecg.shop.mapper.CmLiveOrdersMapper;
import org.jeecg.shop.mapper.CmLiveOrdersServeMapper;
import org.jeecg.shop.mapper.CmLiveServeProviderMapper;
import org.jeecg.shop.service.ICmLiveOrdersServeService;
import org.jeecg.shop.service.ICmServeProviderSyncService;
import org.jeecg.shop.vo.CancelServeOrderVo;
import org.jeecg.shop.vo.ServeFinishedVo;
import org.jeecg.shop.vo.ServeStartVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 服务单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
@Service
public class CmLiveOrdersServeServiceImpl extends ServiceImpl<CmLiveOrdersServeMapper, CmLiveOrdersServe> implements ICmLiveOrdersServeService {

    @Autowired
    private CmLiveServeProviderMapper cmLiveServeProviderMapper;
    @Autowired
    private ICmServeProviderSyncService serveProviderSyncService;
    @Autowired
    private CmLiveOrdersMapper cmLiveOrdersMapper;

    /**
     * 人员分配
     * @param serceId 服务单id
     * @param userId 当前用户id
     * @param serveUserId 服务人员id
     * @return void
     * @author hanbin
     * @date 2024/9/27 15:25
     */
    @Override
    public void allocation(String serceId, String userId, String serveUserId) {
        CmLiveOrdersServe cmLiveOrdersServe = getById(serceId);
        if(cmLiveOrdersServe == null){
            throw new JeecgBootException("服务单不存在");
        }
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if(sysUser.getRoleCode().contains("storeUser")){
            LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
                    .eq(CmLiveServeProvider::getUserId, sysUser.getId());
            CmLiveServeProvider liveServeProvider = cmLiveServeProviderMapper.selectOne(query);
            userId = liveServeProvider.getSupplierId();
        }
        //服务单是否属于当前服务机构
        if(!cmLiveOrdersServe.getServeProviderId().equals(userId)){
            throw new JeecgBootException("服务机构不一致，无法指派服务人员");
        }
        // 校验服务单状态,已经分配过人
        if(!ServeStatusEnum.NO_ALLOCATION.getStatus().equals(cmLiveOrdersServe.getServeStatus())){
            throw new JeecgBootException("已指派服务人员");
        }
        LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
                .eq(CmLiveServeProvider::getId, serveUserId)
                .eq(CmLiveServeProvider::getSupplierId, userId);
        CmLiveServeProvider liveServeProvider = cmLiveServeProviderMapper.selectOne(query);
        if(liveServeProvider == null){
            throw new JeecgBootException("服务人员不合法");
        }
        // 2.更新机构服务人员
        lambdaUpdate()
                .set(CmLiveOrdersServe::getInstitutionStaffId, serveUserId)
                .set(CmLiveOrdersServe::getServeStatus, ServeStatusEnum.NO_SERVED.getStatus())
                .eq(CmLiveOrdersServe::getId, serceId)
                .update();
    }

    /**
     * 取消服务（已付款）
     * @return void
     * @author hanbin
     * @date 2024/10/12 14:41
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelByProvider(CancelServeOrderVo cancelServeOrderVo, String userId) {

        // 1.取消服务校验
        CmLiveOrdersServe ordersServe = getOne(new LambdaQueryWrapper<CmLiveOrdersServe>().eq(CmLiveOrdersServe::getOrdersId, cancelServeOrderVo.getServeId()));
        // 1.1.校验服务所属机构、服务人员
        if(ordersServe == null){
            throw new JeecgBootException("服务单不存在");
        }
        //服务单是否属于当前服务机构
        if(!ordersServe.getServeProviderId().equals(userId)){
            throw new JeecgBootException("只允许取消自己的服务订单");
        }
        // 1.2.校验状态
        if(!ServeStatusEnum.NO_SERVED.getStatus().equals(ordersServe.getServeStatus())){
            throw new JeecgBootException("当前不可自行取消订单，如需取消需联系管理员");
        }
        Date date = Date.from(ordersServe.getServeStartTime().atZone(ZoneId.systemDefault()).toInstant());
        if (DateUtils.calculateTimeDifference(date) < 120) {
            throw new JeecgBootException("预约时间距离当前不足两小时，当前不可自行取消订单，如需取消需联系管理员");
        }
        // 2.删除服务单
       updateByIdAndServeProviderId(ordersServe.getId(),cancelServeOrderVo.getCancelReason());

        //6.订单状态变更
        CmLiveOrders cmLiveOrders = new CmLiveOrders();
        cmLiveOrders.setId(ordersServe.getOrdersId());
        cmLiveOrders.setOrdersStatus(OrderStatusEnum.DISPATCHING.getStatus());
        cmLiveOrdersMapper.updateById(cmLiveOrders);
    }

    public void updateByIdAndServeProviderId(String id,String cancelReason) {
        CmLiveOrdersServe CmLiveOrdersServe = new CmLiveOrdersServe();
        CmLiveOrdersServe.setId(id);
        CmLiveOrdersServe.setInstitutionStaffId("");
        CmLiveOrdersServe.setCancelReason(cancelReason);
        CmLiveOrdersServe.setCancelTime(new Date());
        CmLiveOrdersServe.setServeStatus(ServeStatusEnum.NO_ALLOCATION.getStatus());
        int count = baseMapper.updateById(CmLiveOrdersServe);
        if (count <= 0) {
            throw new JeecgBootException("请求失败");
        }
    }

    @Override
    public void serveStart(ServeStartVo serveStartVo, String serveProviderId) {
        // 校验服务单是否所欲当前机构,或服务人员
        CmLiveOrdersServe ordersServe = lambdaQuery()
                .eq(CmLiveOrdersServe::getId, serveStartVo.getId())
                .eq(CmLiveOrdersServe::getInstitutionStaffId, serveProviderId)
                .one();
        // 服务单判空
        if(ordersServe == null){
            throw new JeecgBootException("服务单不存在");
        }
        //服务单是否属于当前服务机构
        if(!ordersServe.getInstitutionStaffId().equals(serveProviderId)){
            throw new JeecgBootException("该服务单不属于您");
        }
        // 校验订单状态是否是待待服务
        if(!ServeStatusEnum.NO_SERVED.getStatus().equals(ordersServe.getServeStatus())){
            throw new JeecgBootException("该服务订单状态不合法");
        }
        // 2.订单开始服务
        CmLiveOrdersServe cmLiveOrdersServe = new CmLiveOrdersServe();
        cmLiveOrdersServe.setServeStatus(ServeStatusEnum.SERVING.getStatus());
        cmLiveOrdersServe.setServeBeforeImgs(serveStartVo.getServeBeforeImgs());
        cmLiveOrdersServe.setServeBeforeIllustrate(serveStartVo.getServeBeforeIllustrate());
        cmLiveOrdersServe.setRealServeStartTime(new Date());
        LambdaUpdateWrapper<CmLiveOrdersServe> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(CmLiveOrdersServe::getId, serveStartVo.getId())
                .eq(CmLiveOrdersServe::getInstitutionStaffId, serveProviderId);
        if (!update(cmLiveOrdersServe,lambdaUpdateWrapper)) {
            throw new DbRuntimeException("更新失败");
        }
    }

    /**
     * 完成服务
     * @param serveFinishedVo
     * @param userId
     * @return void
     * @author hanbin
     * @date 2024/9/27 16:59
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void serveFinished(ServeFinishedVo serveFinishedVo, String userId) {
        // 1.校验服务单是否可以开始
        // 1.1.校验服务单是否所欲当前机构,或服务人员
        CmLiveOrdersServe ordersServe = getById(serveFinishedVo.getId());
        // 服务单判空
        if(ordersServe == null){
            throw new JeecgBootException("服务单不存在");
        }
        //服务单是否属于当前服务机构
        if(!ordersServe.getInstitutionStaffId().equals(userId)){
            throw new JeecgBootException("该服务单不属于您");
        }
        // 校验订单状态是否是待待服务
        if(!ServeStatusEnum.SERVING.getStatus().equals(ordersServe.getServeStatus())){
            throw new JeecgBootException("该服务订单状态不合法");
        }

        // 3.服务完成订单数
        countServeTimesAndAcceptanceNum(userId);

        // 2.订单完成服务
        CmLiveOrdersServe cmLiveOrdersServe = new CmLiveOrdersServe();
        cmLiveOrdersServe.setId(serveFinishedVo.getId());
        cmLiveOrdersServe.setServeStatus(ServeStatusEnum.SERVE_FINISHED.getStatus());
        cmLiveOrdersServe.setRealServeEndTime(new Date());
        cmLiveOrdersServe.setServeAfterImgs(serveFinishedVo.getServeAfterImgs());
        cmLiveOrdersServe.setServeAfterIllustrate(serveFinishedVo.getServeAfterIllustrate());
        boolean updateResult = updateById(cmLiveOrdersServe);
        if (!updateResult) {
            throw new DbRuntimeException("更新失败");
        }
    }

    @Override
    public IPage<CmLiveOrdersServe> pageList(Page<CmLiveOrdersServe> page, CmLiveOrdersServe cmLiveOrdersServe, String userId) {
        return baseMapper.pageList(page, cmLiveOrdersServe, userId);
    }

    /**
     * 同步服务单数
     * @param id
     * @return void
     * @author hanbin
     * @date 2024/9/27 16:58
     */
    public void countServeTimesAndAcceptanceNum(String id) {
        ServeProviderSync serveProviderSync = new ServeProviderSync();
        serveProviderSync.setId(id);
        List<Integer> serveTimes = countServeTimes(id);
        //由于调用saveOrUpdate时遇到null不更新，这里如果为空设置为空list
        if (CollectionUtils.isEmpty(serveTimes)) {
            throw new JeecgBootException("操作失败");
        }
        serveProviderSync.setServeTimes(serveTimes);
        Long acceptanceNum = countNoServedNum(id);
        serveProviderSync.setAcceptanceNum(Integer.parseInt(acceptanceNum.toString()));
        serveProviderSyncService.saveOrUpdate(serveProviderSync);
    }

    /**
     * 转换预约时间
     * @param serveProviderId
     * @return List<Integer>
     * @author hanbin
     * @date 2024/9/27 16:42
     */
    public List<Integer> countServeTimes(String serveProviderId) {

        List<CmLiveOrdersServe> list = lambdaQuery()
                .eq(CmLiveOrdersServe::getInstitutionStaffId, serveProviderId)
                .in(CmLiveOrdersServe::getServeStatus, Arrays.asList(ServeStatusEnum.NO_ALLOCATION.getStatus(), ServeStatusEnum.NO_SERVED.getStatus(), ServeStatusEnum.SERVING.getStatus()))
                .select(CmLiveOrdersServe::getServeStartTime)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        // 将预约时间转换成指定格式
        return list.stream()
                .map(ordersServe -> DateUtils.getFormatDate(ordersServe.getServeStartTime(), "yyyMMddHH").intValue())
                .distinct()
                .collect(Collectors.toList());
    }

    public Long countNoServedNum(String serveProviderId) {
        return lambdaQuery()
                .eq(CmLiveOrdersServe::getInstitutionStaffId, serveProviderId)
                .in(CmLiveOrdersServe::getServeStatus, Arrays.asList(ServeStatusEnum.NO_ALLOCATION.getStatus(), ServeStatusEnum.NO_SERVED.getStatus(), ServeStatusEnum.SERVING.getStatus()))
                .count();
    }
}
