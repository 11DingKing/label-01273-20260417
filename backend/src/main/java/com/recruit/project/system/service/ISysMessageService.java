package com.recruit.project.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.project.system.domain.SysMessage;

import java.util.List;

/**
 * 消息通知服务接口
 *
 * @author Recruit
 */
public interface ISysMessageService extends IService<SysMessage> {

    /**
     * 查询消息列表
     */
    List<SysMessage> selectMessageList(SysMessage message);

    /**
     * 查询用户消息列表
     */
    List<SysMessage> selectMessageListByUserId(Long userId);

    /**
     * 查询消息详情
     */
    SysMessage selectMessageById(Long messageId);

    /**
     * 发送消息
     */
    int sendMessage(SysMessage message);

    /**
     * 标记消息已读
     */
    int markAsRead(Long messageId);

    /**
     * 标记全部已读
     */
    int markAllAsRead(Long userId);

    /**
     * 删除消息
     */
    int deleteMessageByIds(Long[] messageIds);

    /**
     * 统计未读消息数量
     */
    int countUnreadMessage(Long userId);

    /**
     * 发送系统通知
     */
    void sendSystemNotice(Long receiverId, String title, String content);

    /**
     * 发送面试通知
     */
    void sendInterviewNotice(Long receiverId, String title, String content, Long bizId);

    /**
     * 发送投递通知
     */
    void sendApplicationNotice(Long receiverId, String title, String content, Long bizId);
}
