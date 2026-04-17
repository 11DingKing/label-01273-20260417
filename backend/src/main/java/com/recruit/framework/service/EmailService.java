package com.recruit.framework.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.Map;

/**
 * 邮件通知服务
 * 
 * 功能：
 * 1. 发送简单文本邮件
 * 2. 发送 HTML 格式邮件
 * 3. 发送模板邮件
 * 4. 异步发送提升性能
 * 
 * 使用场景：
 * - 面试邀请通知
 * - 投递状态变更通知
 * - 录用通知
 * - 系统通知
 * 
 * @author recruit-system
 * @since 1.0.0
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;

    /**
     * 检查邮件服务是否可用
     */
    public boolean isAvailable() {
        return emailEnabled && mailSender != null && !from.isEmpty();
    }

    /**
     * 发送简单文本邮件
     *
     * @param to      收件人
     * @param subject 主题
     * @param content 内容
     */
    @Async
    public void sendSimpleMail(String to, String subject, String content) {
        if (!isAvailable()) {
            log.warn("邮件服务未启用，跳过发送: to={}, subject={}", to, subject);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
            log.info("发送简单邮件成功: to={}, subject={}", to, subject);
        } catch (Exception e) {
            log.error("发送简单邮件失败: to={}, subject={}, error={}", to, subject, e.getMessage());
        }
    }

    /**
     * 发送 HTML 格式邮件
     *
     * @param to      收件人
     * @param subject 主题
     * @param html    HTML 内容
     */
    @Async
    public void sendHtmlMail(String to, String subject, String html) {
        if (!isAvailable()) {
            log.warn("邮件服务未启用，跳过发送: to={}, subject={}", to, subject);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("发送 HTML 邮件成功: to={}, subject={}", to, subject);
        } catch (MessagingException e) {
            log.error("发送 HTML 邮件失败: to={}, subject={}, error={}", to, subject, e.getMessage());
        }
    }

    /**
     * 发送模板邮件（简化版本，使用预定义模板）
     *
     * @param to           收件人
     * @param subject      主题
     * @param templateName 模板名称
     * @param variables    模板变量
     */
    @Async
    public void sendTemplateMail(String to, String subject, String templateName, Map<String, Object> variables) {
        if (!isAvailable()) {
            log.warn("邮件服务未启用，跳过发送: to={}, subject={}", to, subject);
            return;
        }

        try {
            // 简化实现：直接使用 HTML 邮件发送
            String html = buildTemplateHtml(templateName, variables);
            sendHtmlMail(to, subject, html);
        } catch (Exception e) {
            log.error("发送模板邮件失败: to={}, subject={}, template={}, error={}", 
                     to, subject, templateName, e.getMessage());
        }
    }
    
    /**
     * 构建模板 HTML（简化实现）
     */
    private String buildTemplateHtml(String templateName, Map<String, Object> variables) {
        StringBuilder html = new StringBuilder();
        html.append("<div style=\"font-family: 'PingFang SC', Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;\">");
        html.append("<div style=\"background: linear-gradient(135deg, #00A6A6, #00C9B1); padding: 30px; border-radius: 10px 10px 0 0;\">");
        html.append("<h1 style=\"color: #fff; margin: 0; font-size: 24px;\">").append(templateName).append("</h1>");
        html.append("</div>");
        html.append("<div style=\"background: #fff; padding: 30px; border: 1px solid #e5e7eb; border-top: none; border-radius: 0 0 10px 10px;\">");
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            html.append("<p style=\"margin: 8px 0;\"><strong>").append(entry.getKey()).append("：</strong>").append(entry.getValue()).append("</p>");
        }
        html.append("</div></div>");
        return html.toString();
    }

    // ==================== 业务邮件方法 ====================

    /**
     * 发送面试邀请邮件
     *
     * @param to            收件人邮箱
     * @param seekerName    求职者姓名
     * @param positionTitle 职位名称
     * @param companyName   公司名称
     * @param interviewTime 面试时间
     * @param location      面试地点
     * @param interviewer   面试官
     */
    @Async
    public void sendInterviewInvitation(String to, String seekerName, String positionTitle,
                                        String companyName, String interviewTime, 
                                        String location, String interviewer) {
        String subject = String.format("【面试邀请】%s - %s", companyName, positionTitle);
        
        String html = String.format("""
            <div style="font-family: 'PingFang SC', Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #00A6A6, #00C9B1); padding: 30px; border-radius: 10px 10px 0 0;">
                    <h1 style="color: #fff; margin: 0; font-size: 24px;">面试邀请</h1>
                </div>
                <div style="background: #fff; padding: 30px; border: 1px solid #e5e7eb; border-top: none; border-radius: 0 0 10px 10px;">
                    <p style="font-size: 16px; color: #1f2937;">尊敬的 <strong>%s</strong>，您好！</p>
                    <p style="color: #4b5563;">感谢您投递简历，我们诚挚地邀请您参加面试：</p>
                    <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <p style="margin: 8px 0;"><strong>公司：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>职位：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>时间：</strong><span style="color: #00A6A6;">%s</span></p>
                        <p style="margin: 8px 0;"><strong>地点：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>面试官：</strong>%s</p>
                    </div>
                    <p style="color: #6b7280; font-size: 14px;">请您准时参加面试，如有疑问请及时联系我们。</p>
                    <p style="color: #6b7280; font-size: 14px;">祝您面试顺利！</p>
                </div>
                <div style="text-align: center; padding: 20px; color: #9ca3af; font-size: 12px;">
                    <p>此邮件由系统自动发送，请勿直接回复</p>
                </div>
            </div>
            """, seekerName, companyName, positionTitle, interviewTime, location, interviewer);
        
        sendHtmlMail(to, subject, html);
    }

    /**
     * 发送投递状态变更通知
     *
     * @param to            收件人邮箱
     * @param seekerName    求职者姓名
     * @param positionTitle 职位名称
     * @param companyName   公司名称
     * @param status        新状态
     */
    @Async
    public void sendApplicationStatusNotification(String to, String seekerName, 
                                                   String positionTitle, String companyName, 
                                                   String status) {
        String subject = String.format("【投递通知】您投递的 %s 职位有新进展", positionTitle);
        
        String statusText = switch (status) {
            case "1" -> "初筛通过";
            case "2" -> "面试邀请";
            case "3" -> "面试中";
            case "4" -> "恭喜您，已被录用";
            case "5" -> "很抱歉，暂不合适";
            default -> "状态更新";
        };
        
        String statusColor = switch (status) {
            case "4" -> "#52c41a";
            case "5" -> "#ff4d4f";
            default -> "#1890ff";
        };
        
        String html = String.format("""
            <div style="font-family: 'PingFang SC', Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #00A6A6, #00C9B1); padding: 30px; border-radius: 10px 10px 0 0;">
                    <h1 style="color: #fff; margin: 0; font-size: 24px;">投递进度通知</h1>
                </div>
                <div style="background: #fff; padding: 30px; border: 1px solid #e5e7eb; border-top: none; border-radius: 0 0 10px 10px;">
                    <p style="font-size: 16px; color: #1f2937;">尊敬的 <strong>%s</strong>，您好！</p>
                    <p style="color: #4b5563;">您投递的职位有新的进展：</p>
                    <div style="background: #f8fafc; padding: 20px; border-radius: 8px; margin: 20px 0;">
                        <p style="margin: 8px 0;"><strong>公司：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>职位：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>状态：</strong><span style="color: %s; font-weight: bold;">%s</span></p>
                    </div>
                    <p style="color: #6b7280; font-size: 14px;">请登录系统查看详细信息。</p>
                </div>
                <div style="text-align: center; padding: 20px; color: #9ca3af; font-size: 12px;">
                    <p>此邮件由系统自动发送，请勿直接回复</p>
                </div>
            </div>
            """, seekerName, companyName, positionTitle, statusColor, statusText);
        
        sendHtmlMail(to, subject, html);
    }

    /**
     * 发送 Offer 通知
     *
     * @param to            收件人邮箱
     * @param seekerName    求职者姓名
     * @param positionTitle 职位名称
     * @param companyName   公司名称
     * @param offerSalary   薪资
     * @param entryDate     入职日期
     */
    @Async
    public void sendOfferNotification(String to, String seekerName, String positionTitle,
                                       String companyName, String offerSalary, String entryDate) {
        String subject = String.format("【录用通知】恭喜您被 %s 录用！", companyName);
        
        String html = String.format("""
            <div style="font-family: 'PingFang SC', Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #52c41a, #95de64); padding: 30px; border-radius: 10px 10px 0 0;">
                    <h1 style="color: #fff; margin: 0; font-size: 24px;">🎉 录用通知</h1>
                </div>
                <div style="background: #fff; padding: 30px; border: 1px solid #e5e7eb; border-top: none; border-radius: 0 0 10px 10px;">
                    <p style="font-size: 16px; color: #1f2937;">尊敬的 <strong>%s</strong>，您好！</p>
                    <p style="color: #4b5563;">恭喜您通过面试，我们很高兴地通知您，您已被正式录用：</p>
                    <div style="background: #f6ffed; padding: 20px; border-radius: 8px; margin: 20px 0; border: 1px solid #b7eb8f;">
                        <p style="margin: 8px 0;"><strong>公司：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>职位：</strong>%s</p>
                        <p style="margin: 8px 0;"><strong>薪资：</strong><span style="color: #ff6b35; font-weight: bold;">%s</span></p>
                        <p style="margin: 8px 0;"><strong>入职日期：</strong><span style="color: #52c41a;">%s</span></p>
                    </div>
                    <p style="color: #4b5563;">请您仔细阅读录用信息，如有任何疑问，请及时与我们联系。</p>
                    <p style="color: #6b7280; font-size: 14px;">期待与您共事！</p>
                </div>
                <div style="text-align: center; padding: 20px; color: #9ca3af; font-size: 12px;">
                    <p>此邮件由系统自动发送，请勿直接回复</p>
                </div>
            </div>
            """, seekerName, companyName, positionTitle, offerSalary, entryDate);
        
        sendHtmlMail(to, subject, html);
    }
}
