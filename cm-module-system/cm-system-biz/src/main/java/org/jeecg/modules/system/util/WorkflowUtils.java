package org.jeecg.modules.system.util;

/**
 * 工作流工具
 *
 * @author may
 */
public class WorkflowUtils {

//    private static final ProcessEngine PROCESS_ENGINE = SpringContextUtils.getBean(ProcessEngine.class);
//    private static final ActHiTaskinstMapper ACT_HI_TASKINST_MAPPER = SpringContextUtils.getBean(ActHiTaskinstMapper.class);
//
//    private static WebSocket webSocket = SpringContextUtils.getBean(WebSocket.class);
//    private static SysBaseApiImpl sysBaseApi = SpringContextUtils.getBean(SysBaseApiImpl.class);
//    /**
//     * 创建一个新任务
//     *
//     * @param currentTask 参数
//     */
//    public static TaskEntity createNewTask(Task currentTask) {
//        TaskEntity task = null;
//        if (ObjectUtil.isNotEmpty(currentTask)) {
//            task = (TaskEntity) PROCESS_ENGINE.getTaskService().newTask();
//            task.setCategory(currentTask.getCategory());
//            task.setDescription(currentTask.getDescription());
//            task.setAssignee(currentTask.getAssignee());
//            task.setName(currentTask.getName());
//            task.setProcessDefinitionId(currentTask.getProcessDefinitionId());
//            task.setProcessInstanceId(currentTask.getProcessInstanceId());
//            task.setTaskDefinitionKey(currentTask.getTaskDefinitionKey());
//            task.setPriority(currentTask.getPriority());
//            task.setCreateTime(new Date());
//            task.setTenantId(oConvertUtils.getString(TenantContext.getTenant(),"0"));
//            PROCESS_ENGINE.getTaskService().saveTask(task);
//        }
//        if (ObjectUtil.isNotNull(task)) {
//            UpdateHiTaskInstCmd updateHiTaskInstCmd = new UpdateHiTaskInstCmd(Collections.singletonList(task.getId()), task.getProcessDefinitionId(), task.getProcessInstanceId());
//            PROCESS_ENGINE.getManagementService().executeCommand(updateHiTaskInstCmd);
//        }
//        return task;
//    }
//
//    /**
//     * 抄送任务
//     *
//     * @param parentTaskList 父级任务
//     * @param userIds        人员id
//     */
//    public static void createCopyTask(List<Task> parentTaskList, List<Long> userIds) {
//        List<Task> list = new ArrayList<>();
//        for (Task parentTask : parentTaskList) {
//            for (Long userId : userIds) {
//                TaskEntity newTask = (TaskEntity) PROCESS_ENGINE.getTaskService().newTask();
//                newTask.setParentTaskId(parentTask.getId());
//                newTask.setAssignee(userId.toString());
//                newTask.setName("【抄送】-" + parentTask.getName());
//                newTask.setProcessDefinitionId(parentTask.getProcessDefinitionId());
//                newTask.setProcessInstanceId(parentTask.getProcessInstanceId());
//                newTask.setTaskDefinitionKey(parentTask.getTaskDefinitionKey());
//                newTask.setTenantId(oConvertUtils.getString(TenantContext.getTenant(),"0"));
//                list.add(newTask);
//            }
//        }
//        PROCESS_ENGINE.getTaskService().bulkSaveTasks(list);
//        if (CollUtil.isNotEmpty(list) && CollUtil.isNotEmpty(parentTaskList)) {
//            String processInstanceId = parentTaskList.get(0).getProcessInstanceId();
//            String processDefinitionId = parentTaskList.get(0).getProcessDefinitionId();
//            List<String> taskIds = StreamUtils.toList(list, Task::getId);
//            ActHiTaskinst actHiTaskinst = new ActHiTaskinst();
//            actHiTaskinst.setProcDefId(processDefinitionId);
//            actHiTaskinst.setProcInstId(processInstanceId);
//            actHiTaskinst.setScopeType(TaskStatusEnum.COPY.getStatus());
//            actHiTaskinst.setTenantId(oConvertUtils.getString(TenantContext.getTenant(),"0"));
//            LambdaUpdateWrapper<ActHiTaskinst> updateWrapper = new LambdaUpdateWrapper<>();
//            updateWrapper.in(ActHiTaskinst::getId, taskIds);
//            ACT_HI_TASKINST_MAPPER.update(actHiTaskinst, updateWrapper);
//            for (Task task : list) {
//                PROCESS_ENGINE.getTaskService().addComment(task.getId(), task.getProcessInstanceId(), TaskStatusEnum.COPY.getStatus(), StrUtil.EMPTY);
//            }
//        }
//    }
//
//    /**
//     * 获取当前任务参与者
//     *
//     * @param taskId 任务id
//     */
//    public static ParticipantVo getCurrentTaskParticipant(String taskId, ISysUserService userService) {
//        ParticipantVo participantVo = new ParticipantVo();
//        List<HistoricIdentityLink> linksForTask = PROCESS_ENGINE.getHistoryService().getHistoricIdentityLinksForTask(taskId);
//        Task task = QueryUtils.taskQuery().taskId(taskId).singleResult();
//        if (task != null && CollUtil.isNotEmpty(linksForTask)) {
//            List<HistoricIdentityLink> groupList = StreamUtils.filter(linksForTask, e -> StringUtils.isNotBlank(e.getGroupId()));
//            if (CollUtil.isNotEmpty(groupList)) {
//                List<String> groupIds = StreamUtils.toList(groupList, e -> String.valueOf(e.getGroupId()));
//                List<String> userIds = userService.selectUserIdsByRoleIds(groupIds);
//                if (CollUtil.isNotEmpty(userIds)) {
//                    participantVo.setGroupIds(groupIds);
//                    List<SysUser> userList = userService.selectListByIds(userIds);
//                    if (CollUtil.isNotEmpty(userList)) {
//                        List<String> userIdList = StreamUtils.toList(userList, SysUser::getId);
//                        List<String> nickNames = StreamUtils.toList(userList, SysUser::getRealname);
//                        participantVo.setCandidate(userIdList);
//                        participantVo.setCandidateName(nickNames);
//                        participantVo.setClaim(!StringUtils.isBlank(task.getAssignee()));
//                    }
//                }
//            } else {
//                List<HistoricIdentityLink> candidateList = StreamUtils.filter(linksForTask, e -> FlowConstant.CANDIDATE.equals(e.getType()));
//                List<String> userIdList = new ArrayList<>();
//                for (HistoricIdentityLink historicIdentityLink : linksForTask) {
//                    try {
//                        userIdList.add(String.valueOf(historicIdentityLink.getUserId()));
//                    } catch (NumberFormatException ignored) {
//
//                    }
//                }
//                List<SysUser> userList = userService.selectListByIds(userIdList);
//                if (CollUtil.isNotEmpty(userList)) {
//                    List<String> userIds = StreamUtils.toList(userList, SysUser::getId);
//                    List<String> nickNames = StreamUtils.toList(userList, SysUser::getRealname);
//                    participantVo.setCandidate(userIds);
//                    participantVo.setCandidateName(nickNames);
//                    // 判断当前任务是否具有多个办理人
//                    if (CollUtil.isNotEmpty(candidateList) && candidateList.size() > 1) {
//                        // 如果 assignee 存在，则设置当前任务已经被认领
//                        participantVo.setClaim(StringUtils.isNotBlank(task.getAssignee()));
//                    }
//                }
//            }
//        }
//        return participantVo;
//    }
//
//    /**
//     * 判断当前节点是否为会签节点
//     *
//     * @param processDefinitionId 流程定义id
//     * @param taskDefinitionKey   流程定义id
//     */
//    public static MultiInstanceVo isMultiInstance(String processDefinitionId, String taskDefinitionKey) {
//        BpmnModel bpmnModel = PROCESS_ENGINE.getRepositoryService().getBpmnModel(processDefinitionId);
//        FlowNode flowNode = (FlowNode) bpmnModel.getFlowElement(taskDefinitionKey);
//        MultiInstanceVo multiInstanceVo = new MultiInstanceVo();
//        //判断是否为并行会签节点
//        if (flowNode.getBehavior() instanceof ParallelMultiInstanceBehavior && ((ParallelMultiInstanceBehavior) flowNode.getBehavior()).getCollectionExpression() != null) {
//            ParallelMultiInstanceBehavior behavior = (ParallelMultiInstanceBehavior) flowNode.getBehavior();
//            Expression collectionExpression = behavior.getCollectionExpression();
//            String assigneeList = collectionExpression.getExpressionText();
//            String assignee = behavior.getCollectionElementVariable();
//            multiInstanceVo.setType(behavior);
//            multiInstanceVo.setAssignee(assignee);
//            multiInstanceVo.setAssigneeList(assigneeList);
//            return multiInstanceVo;
//            //判断是否为串行会签节点
//        } else if (flowNode.getBehavior() instanceof SequentialMultiInstanceBehavior && ((SequentialMultiInstanceBehavior) flowNode.getBehavior()).getCollectionExpression() != null) {
//            SequentialMultiInstanceBehavior behavior = (SequentialMultiInstanceBehavior) flowNode.getBehavior();
//            Expression collectionExpression = behavior.getCollectionExpression();
//            String assigneeList = collectionExpression.getExpressionText();
//            String assignee = behavior.getCollectionElementVariable();
//            multiInstanceVo.setType(behavior);
//            multiInstanceVo.setAssignee(assignee);
//            multiInstanceVo.setAssigneeList(assigneeList);
//            return multiInstanceVo;
//        }
//        return null;
//    }
//
//    /**
//     * 获取当前流程状态
//     *
//     * @param taskId 任务id
//     */
//    public static String getBusinessStatusByTaskId(String taskId) {
//        HistoricTaskInstance historicTaskInstance = QueryUtils.hisTaskInstanceQuery().taskId(taskId).singleResult();
//        HistoricProcessInstance historicProcessInstance = QueryUtils.hisInstanceQuery(historicTaskInstance.getProcessInstanceId()).singleResult();
//        return historicProcessInstance.getBusinessStatus();
//    }
//
//    /**
//     * 获取当前流程状态
//     *
//     * @param businessKey 业务id
//     */
//    public static String getBusinessStatus(String businessKey) {
//        HistoricProcessInstance historicProcessInstance = QueryUtils.hisBusinessKeyQuery(businessKey).singleResult();
//        return historicProcessInstance.getBusinessStatus();
//    }
//
//    /**
//     * 发送消息
//     *
//     * @param list        任务
//     * @param name        流程名称
//     * @param messageType 消息类型
//     * @param message     消息内容，为空则发送默认配置的消息内容
//     */
//    public static void sendMessage(List<Task> list, String name, String messageType, String message, ISysUserService userService) {
//        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
//        Set<String> userIds = new HashSet<>();
//        if (StringUtils.isBlank(message)) {
//            message = "有新的【" + name + "】单据已经提交至您的待办，请您及时处理。";
//        }
//        String taskName = "";
//        for (Task t : list) {
//            taskName = t.getName();
//            ParticipantVo taskParticipant = WorkflowUtils.getCurrentTaskParticipant(t.getId(), userService);
//            if (CollUtil.isNotEmpty(taskParticipant.getGroupIds())) {
//                List<String> userIdList = userService.selectUserIdsByRoleIds(taskParticipant.getGroupIds());
//                if (CollUtil.isNotEmpty(userIdList)) {
//                    userIds.addAll(userIdList);
//                }
//            }
//            List<String> candidate = taskParticipant.getCandidate();
//            if (CollUtil.isNotEmpty(candidate)) {
//                userIds.addAll(candidate);
//            }
//        }
//        if (CollUtil.isNotEmpty(userIds)) {
//            List<SysUser> userList = userService.selectListByIds(new ArrayList<>(userIds));
//            String[] mes = messageType.split(",");
//            for (String code : mes) {
//                MessageTypeEnum messageTypeEnum = MessageTypeEnum.getByCode(code);
//                if (ObjectUtil.isNotEmpty(messageTypeEnum)) {
//                    switch (messageTypeEnum) {
//                        case SYSTEM_MESSAGE:
//                            for(SysUser user : userList){
//                                MessageDTO md = new MessageDTO(sysUser.getRealname(),user.getUsername(),name,"");
//                                md.setToAll(false);
//                                md.setType(org.jeecg.common.constant.enums.MessageTypeEnum.XT.getType());
//                                md.setTemplateCode(CommonSendStatus.TZMB_BPM_CUIBAN);
//                                Map<String, Object> data = new HashMap<>();
//                                data.put("bpm_name",name);
//                                data.put("bpm_task",taskName);
//                                data.put("datetime", DateUtils.getDate("yyyy-MM-dd HH:mm:ss"));
//                                data.put("remark",message);
//                                md.setData(data);
//                                sysBaseApi.sendTemplateMessage(md);
//                            }
//                            break;
//                        case EMAIL_MESSAGE:
////                            MailUtils.sendText(StreamUtils.join(userList, UserDTO::getEmail), "单据审批提醒", message);
//                            break;
//                        case SMS_MESSAGE:
//                            //todo 短信发送
//                            break;
//                    }
//                }
//            }
//        }
//    }
//
//    /**
//     * 根据任务id查询 当前用户的任务，检查 当前人员 是否是该 taskId 的办理人
//     *
//     * @param taskId 任务id
//     * @return 结果
//     */
//    public static Task getTaskByCurrentUser(String taskId) {
//        LoginUser user= (LoginUser)SecurityUtils.getSubject().getPrincipal();
//        TaskQuery taskQuery = QueryUtils.taskQuery();
//        taskQuery.taskId(taskId).taskCandidateOrAssigned(String.valueOf(user.getId()));
//
//        String roles = user.getRoleCode();
//        if (StringUtils.isNotEmpty(roles)) {
//            String[] role = roles.split(",");
//            List<String> groupIds = new ArrayList<>();
//            for (String r : role) {
//                groupIds.add(r);
//            }
//            taskQuery.taskCandidateGroupIn(groupIds);
//        }
//        return taskQuery.singleResult();
//    }
}
