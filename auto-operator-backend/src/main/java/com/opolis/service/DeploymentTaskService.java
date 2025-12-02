package com.opolis.service;

import com.opolis.dto.response.DeploymentTaskListResponse;
import com.opolis.dto.response.DeploymentTaskResponse;
import com.opolis.entity.DeploymentTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 部署任务服务接口
 */
public interface DeploymentTaskService {

    /**
     * 创建部署任务
     *
     * @param task 部署任务
     * @return 创建的部署任务
     */
    DeploymentTask create(DeploymentTask task);

    /**
     * 更新部署任务
     *
     * @param id   任务ID
     * @param task 部署任务
     * @return 更新后的部署任务
     */
    DeploymentTask update(Long id, DeploymentTask task);

    /**
     * 删除部署任务
     *
     * @param id 任务ID
     */
    void delete(Long id);

    /**
     * 根据ID查询部署任务
     *
     * @param id 任务ID
     * @return 部署任务
     */
    Optional<DeploymentTask> findById(Long id);

    /**
     * 根据名称查询部署任务
     *
     * @param name 任务名称
     * @return 部署任务
     */
    Optional<DeploymentTask> findByName(String name);

    /**
     * 根据服务器ID查询部署任务列表
     *
     * @param serverId 服务器ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByServerId(Long serverId);

    /**
     * 根据服务ID查询部署任务列表
     *
     * @param serviceId 服务ID
     * @return 部署任务列表
     */
    List<DeploymentTask> findByServiceId(Long serviceId);

    /**
     * 根据多条件分页查询部署任务
     *
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param name       名称
     * @param taskType   任务类型
     * @param status     状态
     * @param priority   优先级
     * @param createdBy  创建者
     * @param pageable   分页参数
     * @return 部署任务分页列表
     */
    Page<DeploymentTask> findByConditions(Long serverId, Long serviceId, String name, DeploymentTask.TaskType taskType,
                                           DeploymentTask.TaskStatus status, DeploymentTask.Priority priority,
                                           String createdBy, Pageable pageable);

    /**
     * 获取部署任务列表响应
     *
     * @param serverId   服务器ID
     * @param serviceId  服务ID
     * @param name       名称
     * @param taskType   任务类型
     * @param status     状态
     * @param priority   优先级
     * @param createdBy  创建者
     * @param page       页码
     * @param size       每页大小
     * @return 部署任务列表响应
     */
    DeploymentTaskListResponse getTaskList(Long serverId, Long serviceId, String name, DeploymentTask.TaskType taskType,
                                            DeploymentTask.TaskStatus status, DeploymentTask.Priority priority,
                                            String createdBy, Integer page, Integer size);

    /**
     * 获取部署任务响应
     *
     * @param id 任务ID
     * @return 部署任务响应
     */
    DeploymentTaskResponse getTaskResponse(Long id);

    /**
     * 执行部署任务
     *
     * @param id 任务ID
     * @return 执行结果
     */
    Map<String, Object> execute(Long id);

    /**
     * 停止部署任务
     *
     * @param id 任务ID
     * @return 停止结果
     */
    Map<String, Object> stop(Long id);

    /**
     * 暂停部署任务
     *
     * @param id 任务ID
     * @return 暂停结果
     */
    Map<String, Object> pause(Long id);

    /**
     * 恢复部署任务
     *
     * @param id 任务ID
     * @return 恢复结果
     */
    Map<String, Object> resume(Long id);

    /**
     * 重试部署任务
     *
     * @param id 任务ID
     * @return 重试结果
     */
    Map<String, Object> retry(Long id);

    /**
     * 回滚部署任务
     *
     * @param id 任务ID
     * @return 回滚结果
     */
    Map<String, Object> rollback(Long id);

    /**
     * 获取任务执行日志
     *
     * @param id    任务ID
     * @param lines 日志行数
     * @return 日志内容
     */
    String getTaskLogs(Long id, Integer lines);

    /**
     * 获取任务执行进度
     *
     * @param id 任务ID
     * @return 执行进度
     */
    Map<String, Object> getTaskProgress(Long id);

    /**
     * 获取任务执行历史
     *
     * @param id 任务ID
     * @return 执行历史
     */
    List<Map<String, Object>> getTaskHistory(Long id);

    /**
     * 创建操作系统安装任务
     *
     * @param serverId     服务器ID
     * @param osType       操作系统类型
     * @param osVersion    操作系统版本
     * @param isoPath      ISO镜像路径
     * @param diskConfig   磁盘配置
     * @param networkConfig 网络配置
     * @param rootPassword root密码
     * @param timezone     时区
     * @param keyboard     键盘布局
     * @param packages     安装包列表
     * @return 任务ID
     */
    Long createOsInstallTask(Long serverId, String osType, String osVersion, String isoPath,
                             Map<String, Object> diskConfig, Map<String, Object> networkConfig,
                             String rootPassword, String timezone, String keyboard, List<String> packages);

    /**
     * 创建服务部署任务
     *
     * @param serverId       服务器ID
     * @param serviceId      服务ID
     * @param version        版本
     * @param packagePath    安装包路径
     * @param installConfig  安装配置
     * @param postInstallCmd 安装后命令
     * @return 任务ID
     */
    Long createServiceDeployTask(Long serverId, Long serviceId, String version, String packagePath,
                                  Map<String, Object> installConfig, String postInstallCmd);

    /**
     * 创建应用部署任务
     *
     * @param serverId      服务器ID
     * @param appName       应用名称
     * @param version       版本
     * @param packagePath   安装包路径
     * @param deployConfig  部署配置
     * @param startCommand  启动命令
     * @param healthCheck   健康检查配置
     * @return 任务ID
     */
    Long createAppDeployTask(Long serverId, String appName, String version, String packagePath,
                              Map<String, Object> deployConfig, String startCommand,
                              Map<String, Object> healthCheck);

    /**
     * 创建配置更新任务
     *
     * @param serverId      服务器ID
     * @param serviceId     服务ID
     * @param configType    配置类型
     * @param configContent 配置内容
     * @param backupConfig  是否备份原配置
     * @return 任务ID
     */
    Long createConfigUpdateTask(Long serverId, Long serviceId, String configType,
                                String configContent, Boolean backupConfig);

    /**
     * 创建补丁安装任务
     *
     * @param serverId    服务器ID
     * @param serviceId   服务ID
     * @param patchType   补丁类型
     * @param patchPath   补丁路径
     * @param patchConfig 补丁配置
     * @return 任务ID
     */
    Long createPatchInstallTask(Long serverId, Long serviceId, String patchType,
                                String patchPath, Map<String, Object> patchConfig);

    /**
     * 获取部署统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getDeploymentStatistics();

    /**
     * 获取部署任务统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getTaskStatistics();

    /**
     * 检查任务名称是否存在
     *
     * @param name      任务名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByName(String name, Long excludeId);

    /**
     * 获取正在运行的任务列表
     *
     * @return 正在运行的任务列表
     */
    List<DeploymentTask> getRunningTasks();

    /**
     * 获取待执行的任务列表
     *
     * @return 待执行的任务列表
     */
    List<DeploymentTask> getPendingTasks();

    /**
     * 获取失败的任务列表
     *
     * @return 失败的任务列表
     */
    List<DeploymentTask> getFailedTasks();

    /**
     * 获取超时的任务列表
     *
     * @return 超时的任务列表
     */
    List<DeploymentTask> getTimeoutTasks();

    /**
     * 清理任务历史
     *
     * @param days 保留天数
     * @return 清理结果
     */
    Map<String, Object> cleanTaskHistory(Integer days);
}