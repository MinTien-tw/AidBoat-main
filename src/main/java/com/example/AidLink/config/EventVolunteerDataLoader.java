// src/main/java/com/example/AidLink/bootstrap/EventVolunteerDataLoader.java
package com.example.AidLink.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.CommandLineRunner;

import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.VolunteerRecruitments;
import com.example.AidLink.repository.EventRepository;
import com.example.AidLink.repository.UsersRepository;
import com.example.AidLink.repository.VolunteerRecruitmentsRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EventVolunteerDataLoader implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final VolunteerRecruitmentsRepository volunteerRecruitmentRepository;
    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedEvents();
        seedVolunteerRecruitments();
    }

    /* ---------------- Utils ---------------- */

    /** 讀取 classpath 圖片；若不存在回傳 1x1 PNG 占位圖 */
    private byte[] loadImageOrPlaceholder(String classpath) {
        try {
            ClassPathResource res = new ClassPathResource(classpath);
            if (res.exists()) {
                Path p = res.getFile().toPath();
                return Files.readAllBytes(p);
            }
        } catch (Exception ignored) {
        }

        // 透明 1x1 PNG
        String tinyPngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8DwHwAFgwJhnrM1YwAAAABJRU5ErkJggg==";
        return Base64.getDecoder().decode(tinyPngBase64);
    }

    /** 同學專案有可能方法叫 findByaccount；兩者都嘗試一下 */
    private Users findCharityUser() {
        try {
            var m = UsersRepository.class.getMethod("findByAccount", String.class);
            return (Users) m.invoke(usersRepository, "charity");
        } catch (NoSuchMethodException e) {
            try {
                var m2 = UsersRepository.class.getMethod("findByaccount", String.class);
                return (Users) m2.invoke(usersRepository, "charity");
            } catch (Exception ex) {
                return null;
            }
        } catch (Exception ex) {
            return null;
        }
    }

    /* ---------------- Seeders ---------------- */

    private void seedEvents() {
        if (eventRepository.count() > 0) {
            System.out.println("[EventVolunteerDataLoader] Event 已有資料，跳過。");
            return;
        }

        Users organizer = findCharityUser();
        if (organizer == null) {
            System.out.println("[EventVolunteerDataLoader] 找不到 organizer (charity)，略過活動假資料。");
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        Event e1 = new Event();
        e1.setUsers(organizer);
        e1.setEventTitle("淨灘行動 – 守護海岸線");
        e1.setEventDescription("號召民眾一同清理海灘垃圾，守護生態環境，並安排海洋保育專題小講座。");
        e1.setEventLocation("台中市大安區海岸公園");
        e1.setEventStartDate(now.plusDays(5));
        e1.setEventEndDate(now.plusDays(5).plusHours(3));
        e1.setEventRegistrationStartAt(now.minusDays(1));
        e1.setEventRegistrationEndAt(now.plusDays(3));
        e1.setEventCapacity(50);
        e1.setAllowWaitlist(true);
        e1.setWaitlistCapacity(20);
        e1.setEventCreatedAt(now);
        e1.setEventUpdatedAt(now);
        e1.setEventImage(loadImageOrPlaceholder("resources/images/淨灘活動.png"));
        e1.setEventImageType("image/png");

        Event e2 = new Event();
        e2.setUsers(organizer);
        e2.setEventTitle("弱勢家庭物資募集");
        e2.setEventDescription("募集日常用品與食品，提供給弱勢家庭與獨居長者，活動結束後會公開透明的物資分配報告。");
        e2.setEventLocation("台中市北屯區社會服務中心");
        e2.setEventStartDate(now.plusDays(10));
        e2.setEventEndDate(now.plusDays(10).plusHours(4));
        e2.setEventRegistrationStartAt(now.minusDays(2));
        e2.setEventRegistrationEndAt(now.plusDays(7));
        e2.setEventCapacity(100);
        e2.setAllowWaitlist(false);
        e2.setEventCreatedAt(now);
        e2.setEventUpdatedAt(now);
        e2.setEventImage(loadImageOrPlaceholder("resources/images/物資募集.png"));
        e2.setEventImageType("image/png");

        Event e3 = new Event();
        e3.setUsers(organizer);
        e3.setEventTitle("公益音樂會 – 愛在樂聲中");
        e3.setEventDescription("由多位音樂人與志工團體合作，透過音樂傳遞關懷，所得款項將全數捐贈至兒童安置機構。");
        e3.setEventLocation("國立台中歌劇院小劇場");
        e3.setEventStartDate(now.plusDays(10));
        e3.setEventEndDate(now.plusDays(10).plusHours(4));
        e3.setEventRegistrationStartAt(now.minusDays(2));
        e3.setEventRegistrationEndAt(now.plusDays(7));
        e3.setEventCapacity(100);
        e3.setAllowWaitlist(false);
        e3.setEventCreatedAt(now);
        e3.setEventUpdatedAt(now);
        e3.setEventImage(loadImageOrPlaceholder("resources/images/音樂會.png"));
        e3.setEventImageType("image/png");

        Event e4 = new Event();
        e4.setUsers(organizer);
        e4.setEventTitle("老人關懷志工服務");
        e4.setEventDescription("志工陪伴長者聊天、協助簡單的體能活動，並安排小型手作活動，增進長輩心靈健康。");
        e4.setEventLocation("南區仁愛養老院");
        e4.setEventStartDate(now.plusDays(10));
        e4.setEventEndDate(now.plusDays(10).plusHours(4));
        e4.setEventRegistrationStartAt(now.minusDays(2));
        e4.setEventRegistrationEndAt(now.plusDays(7));
        e4.setEventCapacity(100);
        e4.setAllowWaitlist(false);
        e4.setEventCreatedAt(now);
        e4.setEventUpdatedAt(now);
        e4.setEventImage(loadImageOrPlaceholder("resources/images/關懷老人.png"));
        e4.setEventImageType("image/png");

        Event e5 = new Event();
        e5.setUsers(organizer);
        e5.setEventTitle("公益植樹日 – 綠化城市");
        e5.setEventDescription("邀請親子家庭一同參加植樹活動，推廣環保理念，每戶家庭可領取一株小樹苗帶回栽種。");
        e5.setEventLocation("台中市中央公園");
        e5.setEventStartDate(now.plusDays(10));
        e5.setEventEndDate(now.plusDays(10).plusHours(4));
        e5.setEventRegistrationStartAt(now.minusDays(2));
        e5.setEventRegistrationEndAt(now.plusDays(7));
        e5.setEventCapacity(100);
        e5.setAllowWaitlist(false);
        e5.setEventCreatedAt(now);
        e5.setEventUpdatedAt(now);
        e5.setEventImage(loadImageOrPlaceholder("resources/images/植樹日.png"));
        e5.setEventImageType("image/png");

        Event e6 = new Event();
        e6.setUsers(organizer);
        e6.setEventTitle("弱勢孩童課後輔導計畫");
        e6.setEventDescription("由志工老師提供國語、數學輔導，協助弱勢家庭孩童在課業上獲得支持，提升學習自信心。");
        e6.setEventLocation("台中市西屯區社區活動中心");
        e6.setEventStartDate(now.plusDays(10));
        e6.setEventEndDate(now.plusDays(10).plusHours(4));
        e6.setEventRegistrationStartAt(now.minusDays(2));
        e6.setEventRegistrationEndAt(now.plusDays(7));
        e6.setEventCapacity(100);
        e6.setAllowWaitlist(false);
        e6.setEventCreatedAt(now);
        e6.setEventUpdatedAt(now);
        e6.setEventImage(loadImageOrPlaceholder("resources/images/關懷孩童.png"));
        e6.setEventImageType("image/png");

        eventRepository.save(e1);
        eventRepository.save(e2);
        eventRepository.save(e3);
        eventRepository.save(e4);
        eventRepository.save(e5);
        eventRepository.save(e6);

        System.out.println("[EventVolunteerDataLoader] 活動假資料初始化完成！");
    }

    private void seedVolunteerRecruitments() {
        if (volunteerRecruitmentRepository.count() > 0) {
            System.out.println("[EventVolunteerDataLoader] VolunteerRecruitment 已有資料，跳過。");
            return;
        }

        Users organizer = findCharityUser();
        LocalDateTime now = LocalDateTime.now();

        VolunteerRecruitments v1 = new VolunteerRecruitments();
        v1.setTitle("物資整理志工");
        v1.setDescription("協助物資分類、上架、打包，需可搬重物。");
        v1.setLocation("台北市內湖區倉庫");
        v1.setStartTime(now.plusDays(2));
        v1.setEndTime(now.plusDays(2).plusHours(6));
        if (organizer != null && organizer.getId() != null) {
            v1.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v2 = new VolunteerRecruitments();
        v2.setTitle("淨灘志工");
        v2.setDescription("協助撿拾海灘垃圾，推廣海洋保育。");
        v2.setLocation("新北市八里左岸公園");
        v2.setStartTime(now.plusDays(3));
        v2.setEndTime(now.plusDays(3).plusHours(5));
        if (organizer != null && organizer.getId() != null) {
            v2.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v3 = new VolunteerRecruitments();
        v3.setTitle("食物包分送志工");
        v3.setDescription("協助分裝食物包，並至社區發放。");
        v3.setLocation("台中市北區社區服務中心");
        v3.setStartTime(now.plusDays(4));
        v3.setEndTime(now.plusDays(4).plusHours(4));
        if (organizer != null && organizer.getId() != null) {
            v3.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v4 = new VolunteerRecruitments();
        v4.setTitle("老人陪伴志工");
        v4.setDescription("陪伴長者聊天、散步，協助簡單活動。");
        v4.setLocation("高雄市三民區養老院");
        v4.setStartTime(now.plusDays(5));
        v4.setEndTime(now.plusDays(5).plusHours(3));
        if (organizer != null && organizer.getId() != null) {
            v4.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v5 = new VolunteerRecruitments();
        v5.setTitle("弱勢孩童課輔志工");
        v5.setDescription("協助國小孩童課後功課輔導。");
        v5.setLocation("台南市東區國小");
        v5.setStartTime(now.plusDays(6));
        v5.setEndTime(now.plusDays(6).plusHours(3));
        if (organizer != null && organizer.getId() != null) {
            v5.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v6 = new VolunteerRecruitments();
        v6.setTitle("愛心義賣志工");
        v6.setDescription("協助攤位布置、義賣商品介紹與販售。");
        v6.setLocation("新竹市東區大遠百前廣場");
        v6.setStartTime(now.plusDays(7));
        v6.setEndTime(now.plusDays(7).plusHours(8));
        if (organizer != null && organizer.getId() != null) {
            v6.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v7 = new VolunteerRecruitments();
        v7.setTitle("醫療服務志工");
        v7.setDescription("支援偏鄉義診活動，協助秩序與病人接待。");
        v7.setLocation("屏東縣潮州鎮衛生所");
        v7.setStartTime(now.plusDays(8));
        v7.setEndTime(now.plusDays(8).plusHours(6));
        if (organizer != null && organizer.getId() != null) {
            v7.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v8 = new VolunteerRecruitments();
        v8.setTitle("植樹活動志工");
        v8.setDescription("協助植樹與環境清理，推廣環保。");
        v8.setLocation("台中市中央公園");
        v8.setStartTime(now.plusDays(9));
        v8.setEndTime(now.plusDays(9).plusHours(5));
        if (organizer != null && organizer.getId() != null) {
            v8.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v9 = new VolunteerRecruitments();
        v9.setTitle("圖書整理志工");
        v9.setDescription("整理二手書籍，協助上架與分類。");
        v9.setLocation("桃園市中壢區圖書館");
        v9.setStartTime(now.plusDays(10));
        v9.setEndTime(now.plusDays(10).plusHours(4));
        if (organizer != null && organizer.getId() != null) {
            v9.setCreatedBy(organizer.getId().toString());
        }

        VolunteerRecruitments v10 = new VolunteerRecruitments();
        v10.setTitle("捐血活動志工");
        v10.setDescription("協助現場秩序維護，為民眾提供指引。");
        v10.setLocation("台北市信義區市政府廣場");
        v10.setStartTime(now.plusDays(11));
        v10.setEndTime(now.plusDays(11).plusHours(6));
        if (organizer != null && organizer.getId() != null) {
            v10.setCreatedBy(organizer.getId().toString());
        }

        volunteerRecruitmentRepository.save(v1);

        System.out.println("[EventVolunteerDataLoader] 志工招募假資料初始化完成！");
    }
}
