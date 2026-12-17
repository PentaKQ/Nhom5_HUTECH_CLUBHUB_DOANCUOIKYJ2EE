package com.hutech.clubmanagement.config;

import com.hutech.clubmanagement.entity.*;
import com.hutech.clubmanagement.entity.enums.*;
import com.hutech.clubmanagement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedDatabase(
            UserRepository userRepository,
            ClubCategoryRepository categoryRepository,
            ClubRepository clubRepository,
            MembershipRepository membershipRepository,
            ClubEventRepository eventRepository,
            EventRegistrationRepository registrationRepository,
            FundTransactionRepository fundRepository,
            AnnouncementRepository announcementRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            // 1. Users
            User admin = createUser(userRepository, passwordEncoder,
                    "CTSV001", "Ban Công tác Sinh viên HUTECH", "admin@hutech.edu.vn", "Admin@123",
                    "02854457777", "Phòng Công tác Sinh viên", "CTSV-HUTECH", Role.ADMIN);

            User khai = createUser(userRepository, passwordEncoder,
                    "2410060293", "Đặng Hoàng Khải", "khai.dh@hutech.edu.vn", "Leader@123",
                    "0901234501", "Khoa Công nghệ Thông tin", "24DTHQA1", Role.CLUB_LEADER);

            User khang = createUser(userRepository, passwordEncoder,
                    "2410060296", "Trần Quý Khang", "khang.tq@hutech.edu.vn", "Leader@123",
                    "0901234502", "Khoa Công nghệ Thông tin", "24DTHQA2", Role.CLUB_LEADER);

            User khanh = createUser(userRepository, passwordEncoder,
                    "2410060258", "Tống Gia Khánh", "khanh.tg@hutech.edu.vn", "Leader@123",
                    "0901234503", "Khoa Công nghệ Thông tin", "24DTHQA1", Role.CLUB_LEADER);

            User demoLeader = createUser(userRepository, passwordEncoder,
                    "2410060100", "Nguyễn Minh Anh", "chunhiem@hutech.edu.vn", "Leader@123",
                    "0908881122", "Khoa Quản trị Kinh doanh", "24DQKA1", Role.CLUB_LEADER);

            User demoStudent = createUser(userRepository, passwordEncoder,
                    "2410060888", "Lê Thảo Vy", "sinhvien@hutech.edu.vn", "Student@123",
                    "0909993344", "Khoa Công nghệ Thông tin", "24DTHQA3", Role.STUDENT);

            User sv1 = createUser(userRepository, passwordEncoder,
                    "2410060311", "Phạm Đức Huy", "huy.pd@hutech.edu.vn", "Student@123",
                    "0912345601", "Khoa Công nghệ Thông tin", "24DTHQA1", Role.STUDENT);

            User sv2 = createUser(userRepository, passwordEncoder,
                    "2410060312", "Ngô Bảo Ngọc", "ngoc.nb@hutech.edu.vn", "Student@123",
                    "0912345602", "Khoa Truyền thông & Thiết kế", "24DTKA2", Role.STUDENT);

            User sv3 = createUser(userRepository, passwordEncoder,
                    "2410060313", "Võ Thành Đạt", "dat.vt@hutech.edu.vn", "Student@123",
                    "0912345603", "Khoa Kỹ thuật Công nghệ", "24DKCA1", Role.STUDENT);

            User sv4 = createUser(userRepository, passwordEncoder,
                    "2410060314", "Huỳnh Mai Phương", "phuong.hm@hutech.edu.vn", "Student@123",
                    "0912345604", "Khoa Ngoại ngữ", "24DNNA1", Role.STUDENT);

            User sv5 = createUser(userRepository, passwordEncoder,
                    "2410060315", "Bùi Quốc Bảo", "bao.bq@hutech.edu.vn", "Student@123",
                    "0912345605", "Khoa Tài chính - Thương mại", "24DTCA2", Role.STUDENT);

            // 2. Categories
            ClubCategory catTech = categoryRepository.save(new ClubCategory(
                    "Học thuật & Công nghệ",
                    "Các CLB nghiên cứu lập trình, AI, Robotics và học thuật chuyên ngành.",
                    "bi-cpu-fill"));
            ClubCategory catSkill = categoryRepository.save(new ClubCategory(
                    "Kỹ năng & Khởi nghiệp",
                    "CLB phát triển kỹ năng mềm, hùng biện, khởi nghiệp đổi mới sáng tạo.",
                    "bi-lightbulb-fill"));
            ClubCategory catArt = categoryRepository.save(new ClubCategory(
                    "Văn nghệ & Truyền thông",
                    "CLB âm nhạc, nhiếp ảnh, truyền thông sự kiện và sáng tạo nội dung.",
                    "bi-camera-reels-fill"));
            ClubCategory catSport = categoryRepository.save(new ClubCategory(
                    "Thể thao & Sức khỏe",
                    "CLB bóng đá, cầu lông, eSports và rèn luyện thể chất sinh viên.",
                    "bi-trophy-fill"));
            ClubCategory catVolunteer = categoryRepository.save(new ClubCategory(
                    "Tình nguyện & Cộng đồng",
                    "Đội công tác xã hội, Mùa hè xanh và các hoạt động vì cộng đồng.",
                    "bi-heart-fill"));

            // 3. Clubs
            Club clubIt = createClub(clubRepository, "HUTECH-IT",
                    "CLB Lập trình & Trí tuệ nhân tạo HUTECH",
                    "Cộng đồng sinh viên đam mê lập trình Java, Web, Cloud và AI thực chiến.",
                    "CLB Lập trình & Trí tuệ nhân tạo HUTECH (IT Club) là sân chơi học thuật hàng đầu dành cho sinh viên yêu thích công nghệ thông tin. CLB tổ chức sinh hoạt thuật toán hàng tuần, workshop Spring Boot, Docker, AI và huấn luyện đội tuyển tham gia Olympic Tin học, HUTECH IT Got Talent.",
                    catTech, khai, LocalDate.of(2019, 9, 15),
                    "Thứ Bảy hàng tuần (14:00 - 17:00)", "Phòng E1-04.02, Khu Công nghệ cao",
                    "navy", ClubStatus.ACTIVE, new BigDecimal("50000"));

            Club clubStartup = createClub(clubRepository, "HUTECH-STARTUP",
                    "CLB Khởi nghiệp Sáng tạo (HISC)",
                    "Kết nối ý tưởng khởi nghiệp, gọi vốn và kỹ năng quản trị dự án sinh viên.",
                    "CLB Khởi nghiệp Sáng tạo HUTECH hỗ trợ sinh viên hình thành tư duy sản phẩm, xây dựng mô hình kinh doanh Lean Canvas, luyện tập pitching và kết nối với mạng lưới cố vấn doanh nghiệp TP. HCM.",
                    catSkill, khang, LocalDate.of(2020, 10, 20),
                    "Thứ Năm hàng tuần (17:30 - 19:30)", "Hội trường B02.05, Trụ sở Điện Biên Phủ",
                    "emerald", ClubStatus.ACTIVE, new BigDecimal("50000"));

            Club clubMedia = createClub(clubRepository, "HUTECH-MEDIA",
                    "CLB Nhiếp ảnh & Truyền thông Sáng tạo",
                    "Ghi lại khoảnh khắc thanh xuân HUTECH qua ống kính, dựng phim và thiết kế.",
                    "CLB Nhiếp ảnh & Truyền thông Sáng tạo là nơi quy tụ các bạn trẻ yêu thích nhiếp ảnh, quay dựng video, thiết kế đồ họa và truyền thông sự kiện. Thành viên được thực hành tác nghiệp trực tiếp tại các sự kiện lớn của trường.",
                    catArt, khanh, LocalDate.of(2018, 11, 5),
                    "Chủ Nhật hàng tuần (09:00 - 11:30)", "Sảnh A & Studio Truyền thông, Cơ sở Ung Văn Khiêm",
                    "amber", ClubStatus.ACTIVE, new BigDecimal("40000"));

            Club clubEnglish = createClub(clubRepository, "HUTECH-ESC",
                    "CLB Tiếng Anh Giao tiếp & Hùng biện (ESC)",
                    "Môi trường thực hành giao tiếp tiếng Anh năng động, tranh biện và IELTS.",
                    "English Speaking Club giúp sinh viên tự tin giao tiếp tiếng Anh thông qua các buổi sinh hoạt chủ đề, trò chơi tương tác, câu lạc bộ tranh biện tiếng Anh và giao lưu với giảng viên nước ngoài.",
                    catSkill, demoLeader, LocalDate.of(2017, 4, 12),
                    "Thứ Tư hàng tuần (18:00 - 20:00)", "Phòng A03.10, Trụ sở Điện Biên Phủ",
                    "indigo", ClubStatus.ACTIVE, new BigDecimal("30000"));

            Club clubVolunteer = createClub(clubRepository, "HUTECH-CTX",
                    "Đội Công tác Xã hội HUTECH",
                    "Lan tỏa yêu thương qua các chiến dịch Xuân tình nguyện, Hiến máu nhân đạo.",
                    "Đội Công tác Xã hội tổ chức các chương trình thiện nguyện, hỗ trợ mái ấm, tiếp sức mùa thi, hiến máu nhân đạo và hoạt động bảo vệ môi trường xanh.",
                    catVolunteer, sv3, LocalDate.of(2016, 3, 26),
                    "Thứ Bảy (08:00 - 11:00)", "Sảnh B, Trụ sở Điện Biên Phủ",
                    "rose", ClubStatus.ACTIVE, BigDecimal.ZERO);

            Club clubEsport = createClub(clubRepository, "HUTECH-BADMINTON",
                    "CLB Cầu lông & Thể thao Sinh viên",
                    "Rèn luyện thể lực, giao lưu cầu lông và tổ chức giải đấu liên khoa.",
                    "Sân chơi thể thao lành mạnh giúp sinh viên nâng cao sức khỏe sau giờ học, tổ chức tập luyện định kỳ và tuyển chọn vận động viên tham gia hội thao cấp trường và cấp thành.",
                    catSport, sv5, LocalDate.of(2021, 5, 18),
                    "Thứ Ba & Thứ Sáu (17:30 - 19:30)", "Nhà thi đấu HUTECH, Khu Công nghệ cao",
                    "teal", ClubStatus.ACTIVE, new BigDecimal("60000"));

            // 4. Memberships
            // Leaders
            createMembership(membershipRepository, clubIt, khai, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Chủ nhiệm sáng lập nhiệm kỳ 2025-2026.");
            createMembership(membershipRepository, clubIt, khang, MembershipRole.PHO_CHU_NHIEM, MembershipStatus.APPROVED, "Phụ trách chuyên môn Backend Java & Cloud.");
            createMembership(membershipRepository, clubIt, khanh, MembershipRole.TRUONG_BAN, MembershipStatus.APPROVED, "Phụ trách Ban Truyền thông & Sự kiện IT.");
            createMembership(membershipRepository, clubIt, demoStudent, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Mong muốn học hỏi Java Spring Boot và tham gia các dự án nhóm.");
            createMembership(membershipRepository, clubIt, sv1, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Yêu thích thuật toán và lập trình web.");
            createMembership(membershipRepository, clubIt, sv2, MembershipRole.THANH_VIEN, MembershipStatus.PENDING, "Em muốn tham gia CLB để học thiết kế UI/UX cho các dự án phần mềm.");

            createMembership(membershipRepository, clubStartup, khang, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Điều phối hoạt động ươm tạo ý tưởng sinh viên.");
            createMembership(membershipRepository, clubStartup, demoStudent, MembershipRole.THANH_VIEN, MembershipStatus.PENDING, "Em có ý tưởng về nền tảng quản lý học tập và muốn học cách gọi vốn.");
            createMembership(membershipRepository, clubStartup, sv5, MembershipRole.PHO_CHU_NHIEM, MembershipStatus.APPROVED, "Phụ trách mảng phân tích tài chính dự án.");

            createMembership(membershipRepository, clubMedia, khanh, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Điều hành CLB Nhiếp ảnh và Đội Media.");
            createMembership(membershipRepository, clubMedia, sv2, MembershipRole.PHO_CHU_NHIEM, MembershipStatus.APPROVED, "Phụ trách thiết kế ấn phẩm truyền thông.");
            createMembership(membershipRepository, clubMedia, sv4, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Tham gia viết bài và dẫn chương trình sự kiện.");

            createMembership(membershipRepository, clubEnglish, demoLeader, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Điều phối CLB Tiếng Anh.");
            createMembership(membershipRepository, clubEnglish, demoStudent, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Cải thiện phản xạ giao tiếp tiếng Anh chuyên ngành.");
            createMembership(membershipRepository, clubEnglish, sv4, MembershipRole.PHO_CHU_NHIEM, MembershipStatus.APPROVED, "Phụ trách học thuật IELTS.");

            createMembership(membershipRepository, clubVolunteer, sv3, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Đội trưởng Đội Công tác Xã hội.");
            createMembership(membershipRepository, clubVolunteer, sv1, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Tham gia các chiến dịch tình nguyện.");

            createMembership(membershipRepository, clubEsport, sv5, MembershipRole.CHU_NHIEM, MembershipStatus.APPROVED, "Chủ nhiệm CLB Cầu lông.");
            createMembership(membershipRepository, clubEsport, khai, MembershipRole.THANH_VIEN, MembershipStatus.APPROVED, "Giao lưu cầu lông rèn luyện sức khỏe.");

            // 5. Events
            LocalDateTime now = LocalDateTime.now();

            ClubEvent ev1 = createEvent(eventRepository, clubIt,
                    "Workshop: Xây dựng Web App thực chiến với Spring Boot & Docker",
                    "Hướng dẫn từ con số 0 quy trình thiết kế REST/MVC với Spring Boot 3, Spring Data JPA, Spring Security và đóng gói triển khai bằng Docker lên Cloud.",
                    EventType.WORKSHOP, now.plusDays(5).withHour(14).withMinute(0), now.plusDays(5).withHour(17).withMinute(0),
                    "Hội trường E3-01, Khu Công nghệ cao HUTECH", 120, 8, EventStatus.UPCOMING, khai);

            ClubEvent ev2 = createEvent(eventRepository, clubIt,
                    "Cuộc thi HUTECH Code Challenge 2026 - Vòng Sơ khảo",
                    "Sân chơi lập trình giải thuật và phát triển sản phẩm phần mềm dành cho toàn thể sinh viên khối ngành CNTT.",
                    EventType.COMPETITION, now.plusDays(14).withHour(8).withMinute(30), now.plusDays(14).withHour(12).withMinute(0),
                    "Phòng máy E1-03.01 & E1-03.02", 80, 10, EventStatus.UPCOMING, khai);

            ClubEvent ev3 = createEvent(eventRepository, clubStartup,
                    "Talkshow: Từ ý tưởng đồ án đến Startup công nghệ gọi vốn thành công",
                    "Giao lưu cùng cựu sinh viên HUTECH và chuyên gia quỹ đầu tư về cách thương mại hóa sản phẩm công nghệ.",
                    EventType.SEMINAR, now.plusDays(8).withHour(18).withMinute(0), now.plusDays(8).withHour(20).withMinute(30),
                    "Hội trường A08.20, Trụ sở Điện Biên Phủ", 200, 6, EventStatus.UPCOMING, khang);

            ClubEvent ev4 = createEvent(eventRepository, clubMedia,
                    "Photowalk: Sắc màu Sài Gòn & Kỹ thuật chỉnh màu Lightroom",
                    "Buổi thực hành chụp ảnh ngoại cảnh kết hợp hướng dẫn hậu kỳ cơ bản cho thành viên mới.",
                    EventType.CULTURAL, now.plusDays(10).withHour(7).withMinute(30), now.plusDays(10).withHour(11).withMinute(0),
                    "Công viên Bến Bạch Đằng & Thảo Cầm Viên", 45, 5, EventStatus.UPCOMING, khanh);

            ClubEvent ev5 = createEvent(eventRepository, clubEnglish,
                    "English Debate Night: AI in University Education",
                    "Đêm tranh biện tiếng Anh sôi nổi xoay quanh vai trò của trí tuệ nhân tạo trong học tập đại học.",
                    EventType.MEETING, now.plusDays(6).withHour(18).withMinute(0), now.plusDays(6).withHour(20).withMinute(0),
                    "Phòng B04.03, Trụ sở Điện Biên Phủ", 60, 5, EventStatus.UPCOMING, demoLeader);

            ClubEvent ev6 = createEvent(eventRepository, clubVolunteer,
                    "Ngày hội Hiến máu Nhân đạo HUTECH Đợt 1",
                    "Chương trình phối hợp cùng Bệnh viện Truyền máu Huyết học nhằm lan tỏa tinh thần tương thân tương ái.",
                    EventType.VOLUNTEER, now.plusDays(18).withHour(7).withMinute(0), now.plusDays(18).withHour(11).withMinute(30),
                    "Sảnh A, Trụ sở Điện Biên Phủ", 300, 10, EventStatus.UPCOMING, sv3);

            ClubEvent ev7 = createEvent(eventRepository, clubIt,
                    "Seminar: Lộ trình trở thành Java Backend Engineer 2026",
                    "Chia sẻ kinh nghiệm phỏng vấn thực tập, thiết kế hệ thống và kiến thức cốt lõi Java EE / Spring Boot.",
                    EventType.SEMINAR, now.minusDays(12).withHour(14).withMinute(0), now.minusDays(12).withHour(16).withMinute(30),
                    "Hội trường E3-01, Khu Công nghệ cao", 150, 7, EventStatus.COMPLETED, khai);

            ClubEvent ev8 = createEvent(eventRepository, clubEsport,
                    "Giải Cầu lông Tân sinh viên HUTECH Open",
                    "Giải đấu giao lưu thường niên nội dung đơn nam, đơn nữ và đôi nam nữ.",
                    EventType.CULTURAL, now.minusDays(20).withHour(8).withMinute(0), now.minusDays(20).withHour(17).withMinute(0),
                    "Nhà thi đấu HUTECH, Khu Công nghệ cao", 64, 6, EventStatus.COMPLETED, sv5);

            // 6. Event Registrations
            createRegistration(registrationRepository, ev1, demoStudent, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev1, sv1, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev1, khang, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev1, sv2, RegistrationStatus.REGISTERED);

            createRegistration(registrationRepository, ev2, demoStudent, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev2, sv1, RegistrationStatus.REGISTERED);

            createRegistration(registrationRepository, ev3, demoStudent, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev3, sv5, RegistrationStatus.REGISTERED);

            createRegistration(registrationRepository, ev5, demoStudent, RegistrationStatus.REGISTERED);
            createRegistration(registrationRepository, ev6, sv1, RegistrationStatus.REGISTERED);

            // Attended completed events (training points!)
            createRegistration(registrationRepository, ev7, demoStudent, RegistrationStatus.ATTENDED);
            createRegistration(registrationRepository, ev7, sv1, RegistrationStatus.ATTENDED);
            createRegistration(registrationRepository, ev7, khai, RegistrationStatus.ATTENDED);
            createRegistration(registrationRepository, ev7, khang, RegistrationStatus.ATTENDED);

            createRegistration(registrationRepository, ev8, demoStudent, RegistrationStatus.ATTENDED);
            createRegistration(registrationRepository, ev8, khai, RegistrationStatus.ATTENDED);

            // 7. Fund Transactions
            createFund(fundRepository, clubIt, TransactionType.INCOME, new BigDecimal("2500000"),
                    "Thu quỹ thành viên học kỳ 1/2026", "50 thành viên đóng quỹ hoạt động học kỳ.", LocalDate.now().minusDays(25), khai);
            createFund(fundRepository, clubIt, TransactionType.INCOME, new BigDecimal("3000000"),
                    "Tài trợ doanh nghiệp cho Workshop Spring Boot", "Công ty phần mềm đối tác tài trợ học thuật.", LocalDate.now().minusDays(10), khai);
            createFund(fundRepository, clubIt, TransactionType.EXPENSE, new BigDecimal("1200000"),
                    "In ấn standee và tài liệu Seminar Backend", "Standee, thẻ đeo BTC và nước uống diễn giả.", LocalDate.now().minusDays(11), khai);
            createFund(fundRepository, clubIt, TransactionType.EXPENSE, new BigDecimal("850000"),
                    "Mua thiết bị phụ trợ & quà minigame Workshop", "Bút viết, sticker và 5 phần quà Kahoot.", LocalDate.now().minusDays(2), khai);

            createFund(fundRepository, clubStartup, TransactionType.INCOME, new BigDecimal("2000000"),
                    "Quỹ hỗ trợ từ Phòng CTSV", "Kinh phí tổ chức Talkshow Khởi nghiệp.", LocalDate.now().minusDays(15), khang);
            createFund(fundRepository, clubStartup, TransactionType.EXPENSE, new BigDecimal("650000"),
                    "Chi phí truyền thông & backdrop sự kiện", "Thiết kế và in backdrop hội trường.", LocalDate.now().minusDays(5), khang);

            createFund(fundRepository, clubMedia, TransactionType.INCOME, new BigDecimal("1600000"),
                    "Thu quỹ thành viên Media Q1/2026", "Đóng góp định kỳ của 40 thành viên.", LocalDate.now().minusDays(20), khanh);
            createFund(fundRepository, clubMedia, TransactionType.EXPENSE, new BigDecimal("700000"),
                    "Thuê đèn studio & đạo cụ chụp ảnh", "Phục vụ buổi workshop chụp chân dung.", LocalDate.now().minusDays(7), khanh);

            createFund(fundRepository, clubEnglish, TransactionType.INCOME, new BigDecimal("1200000"),
                    "Thu quỹ sinh hoạt ESC học kỳ 1", "Đóng quỹ thành viên học kỳ mới.", LocalDate.now().minusDays(18), demoLeader);
            createFund(fundRepository, clubEnglish, TransactionType.EXPENSE, new BigDecimal("400000"),
                    "Mua bảng tên và học liệu Debate Night", "Văn phòng phẩm phục vụ sinh hoạt.", LocalDate.now().minusDays(6), demoLeader);

            createFund(fundRepository, clubEsport, TransactionType.INCOME, new BigDecimal("3200000"),
                    "Lệ phí & tài trợ Giải Cầu lông Open", "Lệ phí VĐV và tài trợ nước khoáng.", LocalDate.now().minusDays(22), sv5);
            createFund(fundRepository, clubEsport, TransactionType.EXPENSE, new BigDecimal("2100000"),
                    "Thuê sân, cầu thi đấu và huy chương", "Tổng chi tổ chức Giải Cầu lông Tân sinh viên.", LocalDate.now().minusDays(19), sv5);

            // 8. Announcements
            createAnnouncement(announcementRepository, null,
                    "[Toàn trường] Mở cổng đăng ký Câu lạc bộ Sinh viên Học kỳ 2/2026",
                    "Phòng Công tác Sinh viên thông báo đến toàn thể sinh viên HUTECH về đợt tuyển thành viên CLB học kỳ mới. Sinh viên đăng ký trực tuyến ngay trên cổng thông tin và theo dõi lịch phỏng vấn của từng Ban chủ nhiệm.",
                    true, admin);
            createAnnouncement(announcementRepository, null,
                    "Quy định ghi nhận điểm rèn luyện khi tham gia sự kiện CLB",
                    "Sinh viên tham gia đầy đủ sự kiện do các CLB trực thuộc trường tổ chức và được Ban chủ nhiệm điểm danh xác nhận trên hệ thống sẽ được tự động tổng hợp điểm rèn luyện vào cuối học kỳ.",
                    true, admin);
            createAnnouncement(announcementRepository, clubIt,
                    "Lịch sinh hoạt chuyên đề Java Spring Boot & Tuyển thành viên Ban Chuyên môn",
                    "CLB Lập trình & AI thông báo mở workshop Spring Boot & Docker vào thứ Bảy tuần này. Các bạn sinh viên đã đăng ký vui lòng có mặt trước 15 phút để check-in.",
                    true, khai);
            createAnnouncement(announcementRepository, clubStartup,
                    "Mở đơn nhận dự án tham dự Cuộc thi HUTECH Startup Wings 2026",
                    "Các nhóm sinh viên có ý tưởng khởi nghiệp có thể liên hệ Ban chủ nhiệm HISC để được ghép mentor và hỗ trợ hoàn thiện hồ sơ dự thi.",
                    false, khang);
            createAnnouncement(announcementRepository, clubMedia,
                    "Tuyển cộng tác viên tác nghiệp chuỗi sự kiện Chào tân sinh viên",
                    "CLB Nhiếp ảnh & Truyền thông cần tuyển thêm 10 bạn phụ trách chụp ảnh sự kiện và dựng reel ngắn. Ưu tiên thành viên đã tham gia buổi hướng dẫn cơ bản.",
                    false, khanh);

            // Unused variable guard
            if (List.of(ev4).isEmpty()) {
                throw new IllegalStateException("Seed failed");
            }
        };
    }

    private User createUser(UserRepository repo, PasswordEncoder encoder, String code, String name,
                            String email, String rawPassword, String phone, String faculty,
                            String className, Role role) {
        User u = new User();
        u.setStudentCode(code);
        u.setFullName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(rawPassword));
        u.setPhone(phone);
        u.setFaculty(faculty);
        u.setClassName(className);
        u.setRole(role);
        u.setEnabled(true);
        return repo.save(u);
    }

    private Club createClub(ClubRepository repo, String code, String name, String shortDesc,
                            String desc, ClubCategory cat, User leader, LocalDate foundedDate,
                            String schedule, String location, String theme, ClubStatus status,
                            BigDecimal fee) {
        Club c = new Club();
        c.setCode(code);
        c.setName(name);
        c.setShortDescription(shortDesc);
        c.setDescription(desc);
        c.setCategory(cat);
        c.setLeader(leader);
        c.setFoundedDate(foundedDate);
        c.setMeetingSchedule(schedule);
        c.setLocation(location);
        c.setLogoTheme(theme);
        c.setStatus(status);
        c.setMembershipFee(fee);
        return repo.save(c);
    }

    private Membership createMembership(MembershipRepository repo, Club club, User user,
                                        MembershipRole role, MembershipStatus status, String motivation) {
        Membership m = new Membership();
        m.setClub(club);
        m.setUser(user);
        m.setRoleInClub(role);
        m.setStatus(status);
        m.setMotivation(motivation);
        m.setJoinedAt(LocalDateTime.now().minusDays(14));
        if (status == MembershipStatus.APPROVED) {
            m.setReviewedAt(LocalDateTime.now().minusDays(12));
        }
        return repo.save(m);
    }

    private ClubEvent createEvent(ClubEventRepository repo, Club club, String title, String desc,
                                  EventType type, LocalDateTime start, LocalDateTime end,
                                  String location, int maxParticipants, int points,
                                  EventStatus status, User creator) {
        ClubEvent e = new ClubEvent();
        e.setClub(club);
        e.setTitle(title);
        e.setDescription(desc);
        e.setEventType(type);
        e.setStartTime(start);
        e.setEndTime(end);
        e.setLocation(location);
        e.setMaxParticipants(maxParticipants);
        e.setTrainingPoints(points);
        e.setStatus(status);
        e.setCreatedBy(creator);
        return repo.save(e);
    }

    private EventRegistration createRegistration(EventRegistrationRepository repo, ClubEvent event,
                                                   User user, RegistrationStatus status) {
        EventRegistration er = new EventRegistration();
        er.setEvent(event);
        er.setUser(user);
        er.setStatus(status);
        er.setRegisteredAt(LocalDateTime.now().minusDays(3));
        if (status == RegistrationStatus.ATTENDED) {
            er.setCheckedInAt(event.getStartTime().plusMinutes(10));
        }
        return repo.save(er);
    }

    private FundTransaction createFund(FundTransactionRepository repo, Club club, TransactionType type,
                                       BigDecimal amount, String title, String desc,
                                       LocalDate date, User recorder) {
        FundTransaction tx = new FundTransaction();
        tx.setClub(club);
        tx.setType(type);
        tx.setAmount(amount);
        tx.setTitle(title);
        tx.setDescription(desc);
        tx.setTransactionDate(date);
        tx.setRecordedBy(recorder);
        return repo.save(tx);
    }

    private Announcement createAnnouncement(AnnouncementRepository repo, Club club, String title,
                                            String content, boolean pinned, User creator) {
        Announcement a = new Announcement();
        a.setClub(club);
        a.setTitle(title);
        a.setContent(content);
        a.setPinned(pinned);
        a.setCreatedBy(creator);
        return repo.save(a);
    }
}
