package com.recruit.project.system.controller;

import com.recruit.common.annotation.Log;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.core.page.TableDataInfo;
import com.recruit.common.enums.BusinessType;
import com.recruit.common.utils.SecurityUtils;
import com.recruit.project.system.domain.SysMessage;
import com.recruit.project.system.service.ISysMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知控制器
 *
 * @author Recruit
 */
@Tag(name = "消息通知")
@RestController
@RequestMapping("/system/message")
public class SysMessageController {

    private final ISysMessageService messageService;

    public SysMessageController(ISysMessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * 获取消息列表
     */
    @Operation(summary = "获取消息列表")
    @GetMapping("/list")
    public TableDataInfo<SysMessage> list(SysMessage message,
                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize) {
        message.setReceiverId(SecurityUtils.getUserId());
        List<SysMessage> list = messageService.selectMessageList(message);
        // 空值安全处理
        if (list == null) {
            return TableDataInfo.success(List.of(), 0);
        }
        // 安全的分页处理
        int total = list.size();
        if (total == 0) {
            return TableDataInfo.success(List.of(), 0);
        }
        int start = (pageNum - 1) * pageSize;
        if (start >= total) {
            return TableDataInfo.success(List.of(), total);
        }
        int end = Math.min(start + pageSize, total);
        List<SysMessage> pageList = list.subList(start, end);
        return TableDataInfo.success(pageList, total);
    }

    /**
     * 获取消息详情
     */
    @Operation(summary = "获取消息详情")
    @GetMapping("/{messageId}")
    public AjaxResult getInfo(@PathVariable Long messageId) {
        SysMessage message = messageService.selectMessageById(messageId);
        // 标记已读
        if (message != null && "0".equals(message.getIsRead())) {
            messageService.markAsRead(messageId);
        }
        return AjaxResult.success(message);
    }

    /**
     * 标记已读
     */
    @Operation(summary = "标记已读")
    @PutMapping("/read/{messageId}")
    public AjaxResult markAsRead(@PathVariable Long messageId) {
        return AjaxResult.success(messageService.markAsRead(messageId));
    }

    /**
     * 全部标记已读
     */
    @Operation(summary = "全部标记已读")
    @PutMapping("/read/all")
    public AjaxResult markAllAsRead() {
        return AjaxResult.success(messageService.markAllAsRead(SecurityUtils.getUserId()));
    }

    /**
     * 删除消息
     */
    @Operation(summary = "删除消息")
    @Log(title = "消息通知", businessType = BusinessType.DELETE)
    @DeleteMapping("/{messageIds}")
    public AjaxResult remove(@PathVariable Long[] messageIds) {
        return AjaxResult.success(messageService.deleteMessageByIds(messageIds));
    }

    /**
     * 获取未读消息数量
     */
    @Operation(summary = "获取未读消息数量")
    @GetMapping("/unread/count")
    public AjaxResult unreadCount() {
        return AjaxResult.success(messageService.countUnreadMessage(SecurityUtils.getUserId()));
    }
}
