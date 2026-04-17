package com.recruit.project.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.project.system.domain.SysMessage;
import com.recruit.project.system.mapper.SysMessageMapper;
import com.recruit.project.system.service.ISysMessageService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息通知服务实现
 *
 * @author Recruit
 */
@Service
public class SysMessageServiceImpl extends ServiceImpl<SysMessageMapper, SysMessage> implements ISysMessageService {

    private final SysMessageMapper messageMapper;

    public SysMessageServiceImpl(SysMessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Override
    public List<SysMessage> selectMessageList(SysMessage message) {
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(message.getReceiverId() != null, SysMessage::getReceiverId, message.getReceiverId())
                .eq(StringUtils.isNotBlank(message.getMsgType()), SysMessage::getMsgType, message.getMsgType())
                .eq(StringUtils.isNotBlank(message.getIsRead()), SysMessage::getIsRead, message.getIsRead())
                .like(StringUtils.isNotBlank(message.getTitle()), SysMessage::getTitle, message.getTitle())
                .eq(SysMessage::getDelFlag, "0")
                .orderByDesc(SysMessage::getSendTime);
        return messageMapper.selectList(wrapper);
    }

    @Override
    public List<SysMessage> selectMessageListByUserId(Long userId) {
        SysMessage message = new SysMessage();
        message.setReceiverId(userId);
        return selectMessageList(message);
    }

    @Override
    public SysMessage selectMessageById(Long messageId) {
        return messageMapper.selectById(messageId);
    }

    @Override
    public int sendMessage(SysMessage message) {
        message.setSendTime(LocalDateTime.now());
        message.setIsRead("0");
        message.setDelFlag("0");
        return messageMapper.insert(message);
    }

    @Override
    public int markAsRead(Long messageId) {
        SysMessage message = new SysMessage();
        message.setMessageId(messageId);
        message.setIsRead("1");
        message.setReadTime(LocalDateTime.now());
        return messageMapper.updateById(message);
    }

    @Override
    public int markAllAsRead(Long userId) {
        LambdaUpdateWrapper<SysMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysMessage::getReceiverId, userId)
                .eq(SysMessage::getIsRead, "0")
                .set(SysMessage::getIsRead, "1")
                .set(SysMessage::getReadTime, LocalDateTime.now());
        return messageMapper.update(null, wrapper);
    }

    @Override
    public int deleteMessageByIds(Long[] messageIds) {
        LambdaUpdateWrapper<SysMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(SysMessage::getMessageId, List.of(messageIds))
                .set(SysMessage::getDelFlag, "1");
        return messageMapper.update(null, wrapper);
    }

    @Override
    public int countUnreadMessage(Long userId) {
        return messageMapper.countUnreadMessage(userId);
    }

    @Override
    @Async
    public void sendSystemNotice(Long receiverId, String title, String content) {
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setMsgType("0");
        message.setSenderName("系统");
        sendMessage(message);
    }

    @Override
    @Async
    public void sendInterviewNotice(Long receiverId, String title, String content, Long bizId) {
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setMsgType("1");
        message.setBizId(bizId);
        message.setBizType("interview");
        message.setSenderName("系统");
        sendMessage(message);
    }

    @Override
    @Async
    public void sendApplicationNotice(Long receiverId, String title, String content, Long bizId) {
        SysMessage message = new SysMessage();
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setMsgType("2");
        message.setBizId(bizId);
        message.setBizType("application");
        message.setSenderName("系统");
        sendMessage(message);
    }
}
