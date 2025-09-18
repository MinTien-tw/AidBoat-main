package com.example.AidLink.config;

import java.util.Base64;
import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.AidLink.entity.DemandItems;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.ItemCategories;
import com.example.AidLink.entity.Items;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.repository.DemandItemsRepository;
import com.example.AidLink.repository.DemandsRepository;
import com.example.AidLink.repository.ItemCategoriesRepository;
import com.example.AidLink.repository.ItemsRepository;
import com.example.AidLink.repository.UsersDetailsRepository;
import com.example.AidLink.repository.UsersRepository;

import jakarta.transaction.Transactional;

@Component
public class DataLoader implements CommandLineRunner {

	@Autowired
    private final UsersDetailsRepository usersDetailsRepository;

	@Autowired
    private final UsersRepository usersRepository;
    
	@Autowired
	private final PasswordEncoder passwordEncoder; // 用於加密密碼

	@Autowired
    private final ItemCategoriesRepository itemCategoriesRepository;

	@Autowired
    private final ItemsRepository itemsRepository;

	@Autowired
    private final DemandsRepository demandsRepository;

	@Autowired
    private final DemandItemsRepository demandItemsRepository;

	
    public DataLoader(UsersRepository usersRepository, UsersDetailsRepository usersDetailsRepository, 
                     PasswordEncoder passwordEncoder, ItemCategoriesRepository itemCategoriesRepository,
                     ItemsRepository itemsRepository, DemandsRepository demandsRepository, DemandItemsRepository demandItemsRepository) {
        this.usersRepository = usersRepository;
        this.usersDetailsRepository = usersDetailsRepository;
        this.passwordEncoder = passwordEncoder;
        this.itemCategoriesRepository = itemCategoriesRepository;
        this.itemsRepository = itemsRepository;
        this.demandsRepository = demandsRepository;
        this.demandItemsRepository = demandItemsRepository;
    }

    @Override
    @Transactional // 確保整個資料載入過程是一個事務，避免部分失敗
    public void run(String... args) throws Exception {
        // 這個檢查很重要，避免每次啟動都重複插入資料
        if (usersRepository.count() == 0) {
            System.out.println("正在初始化假資料...");

            // 一般使用者
            Users user1 = new Users();
            user1.setAccount("user");
            user1.setPassword(passwordEncoder.encode("user")); // 加密密碼
            user1.setRole("USER");
            user1.setStatus(true);
            usersRepository.save(user1);
            UsersDetail Detail1 = new UsersDetail();
            Detail1.setFullname("小叮噹");
            Detail1.setEmail("user1@example.com");
            Detail1.setUsers(user1); // 將 user1 實例設定給 detail1
            usersDetailsRepository.save(Detail1);

            // 慈善團體
            Users charity1 = new Users();
            charity1.setAccount("charity");
            charity1.setPassword(passwordEncoder.encode("charity")); // 加密密碼
            charity1.setRole("CHARITY");
            charity1.setStatus(true);
            usersRepository.save(charity1);
            UsersDetail Detail2 = new UsersDetail();
            Detail2.setFullname("愛心基金會");
            Detail2.setEmail("charity1@example.com");
            Detail2.setUsers(charity1);
            
            // 為 charity 帳號添加一張預設圖片
            // 這是一個簡單的 1x1 像素的紅色 PNG 圖片（Base64 編碼）
            String base64Image = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
            byte[] imageData = Base64.getDecoder().decode(base64Image);
            Detail2.setPicture(imageData);
            
            usersDetailsRepository.save(Detail2);
            
            Users charity2 = new Users();
            charity2.setAccount("charity1");
            charity2.setPassword(passwordEncoder.encode("charity1")); // 加密密碼
            charity2.setRole("CHARITY");
            charity2.setStatus(true);
            usersRepository.save(charity2);
            UsersDetail charityDetail1 = new UsersDetail();
            charityDetail1.setFullname("映星學苑");
            charityDetail1.setEmail("star@charity.org");
            charityDetail1.setUsers(charity2);
            charityDetail1.setPicture(imageData);
            usersDetailsRepository.save(charityDetail1);
            
            Users charity3 = new Users();
            charity3.setAccount("charity2");
            charity3.setPassword(passwordEncoder.encode("charity2")); // 加密密碼
            charity3.setRole("CHARITY");
            charity3.setStatus(true);
            usersRepository.save(charity3);
            UsersDetail charityDetail2 = new UsersDetail();
            charityDetail2.setFullname("蒔慧協會");
            charityDetail2.setEmail("wisdom@charity.org");
            charityDetail2.setUsers(charity3);
            charityDetail2.setPicture(imageData);
            usersDetailsRepository.save(charityDetail2);
            
            Users charity4 = new Users();
            charity4.setAccount("charity3");
            charity4.setPassword(passwordEncoder.encode("charity3")); // 加密密碼
            charity4.setRole("CHARITY");
            charity4.setStatus(true);
            usersRepository.save(charity4);
            UsersDetail charityDetail3 = new UsersDetail();
            charityDetail3.setFullname("晴川關懷協會");
            charityDetail3.setEmail("care@charity.org");
            charityDetail3.setUsers(charity4);
            charityDetail3.setPicture(imageData);
            usersDetailsRepository.save(charityDetail3);
            
            Users charity5 = new Users();
            charity5.setAccount("charity4");
            charity5.setPassword(passwordEncoder.encode("charity4")); // 加密密碼
            charity5.setRole("CHARITY");
            charity5.setStatus(true);
            usersRepository.save(charity5);
            UsersDetail charityDetail4 = new UsersDetail();
            charityDetail4.setFullname("沃壤社會企業");
            charityDetail4.setEmail("soil@charity.org");
            charityDetail4.setUsers(charity5);
            charityDetail4.setPicture(imageData);
            usersDetailsRepository.save(charityDetail4);
            
            Users charity6 = new Users();
            charity6.setAccount("charity5");
            charity6.setPassword(passwordEncoder.encode("charity5")); // 加密密碼
            charity6.setRole("CHARITY");
            charity6.setStatus(true);
            usersRepository.save(charity6);
            UsersDetail charityDetail5 = new UsersDetail();
            charityDetail5.setFullname("靜水支持中心");
            charityDetail5.setEmail("calm@charity.org");
            charityDetail5.setUsers(charity6);
            charityDetail5.setPicture(imageData);
            usersDetailsRepository.save(charityDetail5);
            
            Users charity7 = new Users();
            charity7.setAccount("charity6");
            charity7.setPassword(passwordEncoder.encode("charity6")); // 加密密碼
            charity7.setRole("CHARITY");
            charity7.setStatus(true);
            usersRepository.save(charity7);
            UsersDetail charityDetail6 = new UsersDetail();
            charityDetail6.setFullname("載舟共益");
            charityDetail6.setEmail("boat@charity.org");
            charityDetail6.setUsers(charity7);
            charityDetail6.setPicture(imageData);
            usersDetailsRepository.save(charityDetail6);
            
            Users charity8 = new Users();
            charity8.setAccount("charity7");
            charity8.setPassword(passwordEncoder.encode("charity7")); // 加密密碼
            charity8.setRole("CHARITY");
            charity8.setStatus(true);
            usersRepository.save(charity8);
            UsersDetail charityDetail7 = new UsersDetail();
            charityDetail7.setFullname("碩果發展協會");
            charityDetail7.setEmail("fruit@charity.org");
            charityDetail7.setUsers(charity8);
            charityDetail7.setPicture(imageData);
            usersDetailsRepository.save(charityDetail7);
            
            Users charity9 = new Users();
            charity9.setAccount("charity8");
            charity9.setPassword(passwordEncoder.encode("charity8")); // 加密密碼
            charity9.setRole("CHARITY");
            charity9.setStatus(true);
            usersRepository.save(charity9);
            UsersDetail charityDetail8 = new UsersDetail();
            charityDetail8.setFullname("本源倡議");
            charityDetail8.setEmail("origin@charity.org");
            charityDetail8.setUsers(charity9);
            charityDetail8.setPicture(imageData);
            usersDetailsRepository.save(charityDetail8);
            
            Users charity10 = new Users();
            charity10.setAccount("charity9");
            charity10.setPassword(passwordEncoder.encode("charity9")); // 加密密碼
            charity10.setRole("CHARITY");
            charity10.setStatus(true);
            usersRepository.save(charity10);
            UsersDetail charityDetail9 = new UsersDetail();
            charityDetail9.setFullname("青穗平台");
            charityDetail9.setEmail("sprout@charity.org");
            charityDetail9.setUsers(charity10);
            charityDetail9.setPicture(imageData);
            usersDetailsRepository.save(charityDetail9);
            
            Users charity11 = new Users();
            charity11.setAccount("charity10");
            charity11.setPassword(passwordEncoder.encode("charity10")); // 加密密碼
            charity11.setRole("CHARITY");
            charity11.setStatus(true);
            usersRepository.save(charity11);
            UsersDetail charityDetail10 = new UsersDetail();
            charityDetail10.setFullname("同塵工作室");
            charityDetail10.setEmail("dust@charity.org");
            charityDetail10.setUsers(charity11);
            charityDetail10.setPicture(imageData);
            usersDetailsRepository.save(charityDetail10);

            // 網站管理員
            Users admin = new Users();
            admin.setAccount("admin");
            admin.setPassword(passwordEncoder.encode("admin")); // 加密密碼
            admin.setRole("ADMIN");
            admin.setStatus(true);
            usersRepository.save(admin);
            UsersDetail Detail3 = new UsersDetail();
            Detail3.setFullname("系統管理員");
            Detail3.setEmail("admin@example.com");
            Detail3.setUsers(admin);
            usersDetailsRepository.save(Detail3);

            System.out.println("假資料初始化完成！");
        } else {
            System.out.println("資料庫已有資料，跳過假資料初始化。");
        }

        // 初始化物品分類假資料
        if (itemCategoriesRepository.count() == 0) {
            System.out.println("正在初始化物品分類假資料...");

            // 衣物類
            ItemCategories clothing = new ItemCategories();
            clothing.setName("衣物類");
            clothing.setStatus(true);
            itemCategoriesRepository.save(clothing);

            // 食品類
            ItemCategories food = new ItemCategories();
            food.setName("食品類");
            food.setStatus(true);
            itemCategoriesRepository.save(food);

            // 書籍類
            ItemCategories books = new ItemCategories();
            books.setName("書籍類");
            books.setStatus(true);
            itemCategoriesRepository.save(books);

            // 電子用品類
            ItemCategories electronics = new ItemCategories();
            electronics.setName("電子用品類");
            electronics.setStatus(true);
            itemCategoriesRepository.save(electronics);

            // 生活用品類
            ItemCategories daily = new ItemCategories();
            daily.setName("生活用品類");
            daily.setStatus(true);
            itemCategoriesRepository.save(daily);

            // 災害救援類
            ItemCategories disaster = new ItemCategories();
            disaster.setName("災害救援類");
            disaster.setStatus(true);
            itemCategoriesRepository.save(disaster);

            System.out.println("物品分類假資料初始化完成！");
        } else {
            System.out.println("物品分類資料庫已有資料，跳過假資料初始化。");
        }

        // 初始化物資假資料
        if (itemsRepository.count() == 0) {
            System.out.println("正在初始化物資假資料...");
            
            // 取得分類和使用者
            ItemCategories clothingCategory = itemCategoriesRepository.findAll().stream()
                .filter(cat -> "衣物類".equals(cat.getName()))
                .findFirst()
                .orElse(null);
            ItemCategories foodCategory = itemCategoriesRepository.findAll().stream()
                .filter(cat -> "食品類".equals(cat.getName()))
                .findFirst()
                .orElse(null);
            ItemCategories booksCategory = itemCategoriesRepository.findAll().stream()
                .filter(cat -> "書籍類".equals(cat.getName()))
                .findFirst()
                .orElse(null);
            ItemCategories disasterCategory = itemCategoriesRepository.findAll().stream()
                .filter(cat -> "災害救援類".equals(cat.getName()))
                .findFirst()
                .orElse(null);
            Users adminUser = usersRepository.findByaccount("admin");
            Users charity1 = usersRepository.findByaccount("charity");
            
            if (clothingCategory != null && adminUser != null) {
                // 衣物類物資
                Items clothing1 = new Items();
                clothing1.setName("兒童外套");
                clothing1.setDescription("適合3-6歲兒童的保暖外套");
                clothing1.setUnit("件");
                clothing1.setStatus(true);
                clothing1.setItemCategories(clothingCategory);
                clothing1.setUser(adminUser);
                clothing1.setUser(charity1);
                itemsRepository.save(clothing1);
                
                Items clothing2 = new Items();
                clothing2.setName("成人T恤");
                clothing2.setDescription("純棉材質，尺寸齊全");
                clothing2.setUnit("件");
                clothing2.setStatus(true);
                clothing2.setItemCategories(clothingCategory);
                clothing2.setUser(adminUser);
                clothing2.setUser(charity1);
                itemsRepository.save(clothing2);
            }

            if (foodCategory != null && adminUser != null) {
                // 食品類物資
                Items food1 = new Items();
                food1.setName("罐頭食品");
                food1.setDescription("營養豐富的罐頭食品");
                food1.setUnit("罐");
                food1.setStatus(true);
                food1.setItemCategories(foodCategory);
                food1.setUser(adminUser);
                food1.setUser(charity1);
                itemsRepository.save(food1);
                
                Items food2 = new Items();
                food2.setName("乾糧");
                food2.setDescription("易保存的乾糧食品");
                food2.setUnit("包");
                food2.setStatus(true);
                food2.setItemCategories(foodCategory);
                food2.setUser(adminUser);
                food2.setUser(charity1);
                itemsRepository.save(food2);
            }
            
            if (booksCategory != null && adminUser != null) {
                // 書籍類物資
                Items book1 = new Items();
                book1.setName("兒童繪本");
                book1.setDescription("適合兒童閱讀的繪本");
                book1.setUnit("本");
                book1.setStatus(true);
                book1.setItemCategories(booksCategory);
                book1.setUser(adminUser);
                book1.setUser(charity1);
                itemsRepository.save(book1);
                
                Items book2 = new Items();
                book2.setName("教科書");
                book2.setDescription("各年級教科書");
                book2.setUnit("本");
                book2.setStatus(true);
                book2.setItemCategories(booksCategory);
                book2.setUser(adminUser);
                book2.setUser(charity1);
                itemsRepository.save(book2);
            }

            if (disasterCategory != null && adminUser != null) {
                // 災害救援類物資
                Items disaster1 = new Items();
                disaster1.setName("帳篷");
                disaster1.setDescription("緊急避難用帳篷，可容納4-6人，防水防風");
                disaster1.setUnit("頂");
                disaster1.setStatus(true);
                disaster1.setItemCategories(disasterCategory);
                disaster1.setUser(adminUser);
                disaster1.setUser(charity1);
                itemsRepository.save(disaster1);

                Items disaster2 = new Items();
                disaster2.setName("毛毯");
                disaster2.setDescription("保暖毛毯，適合緊急避難和臨時安置使用");
                disaster2.setUnit("條");
                disaster2.setStatus(true);
                disaster2.setItemCategories(disasterCategory);
                disaster2.setUser(adminUser);
                disaster2.setUser(charity1);
                itemsRepository.save(disaster2);

                Items disaster3 = new Items();
                disaster3.setName("雨衣");
                disaster3.setDescription("防水雨衣，適合豪雨和颱風期間使用");
                disaster3.setUnit("件");
                disaster3.setStatus(true);
                disaster3.setItemCategories(disasterCategory);
                disaster3.setUser(adminUser);
                disaster3.setUser(charity1);
                itemsRepository.save(disaster3);

                Items disaster4 = new Items();
                disaster4.setName("食物");
                disaster4.setDescription("緊急救援用乾糧、罐頭等易保存食品");
                disaster4.setUnit("份");
                disaster4.setStatus(true);
                disaster4.setItemCategories(disasterCategory);
                disaster4.setUser(adminUser);
                disaster4.setUser(charity1);
                itemsRepository.save(disaster4);

                Items disaster5 = new Items();
                disaster5.setName("飲用水");
                disaster5.setDescription("緊急救援用瓶裝水，確保飲水安全");
                disaster5.setUnit("瓶");
                disaster5.setStatus(true);
                disaster5.setItemCategories(disasterCategory);
                disaster5.setUser(adminUser);
                disaster5.setUser(charity1);
                itemsRepository.save(disaster5);

                Items disaster6 = new Items();
                disaster6.setName("手電筒");
                disaster6.setDescription("LED手電筒，配備電池，適合停電時使用");
                disaster6.setUnit("支");
                disaster6.setStatus(true);
                disaster6.setItemCategories(disasterCategory);
                disaster6.setUser(adminUser);
                disaster6.setUser(charity1);
                itemsRepository.save(disaster6);

                Items disaster7 = new Items();
                disaster7.setName("急救包");
                disaster7.setDescription("基本急救用品，包含繃帶、消毒水、止痛藥等");
                disaster7.setUnit("個");
                disaster7.setStatus(true);
                disaster7.setItemCategories(disasterCategory);
                disaster7.setUser(adminUser);
                disaster7.setUser(charity1);
                itemsRepository.save(disaster7);

                Items disaster8 = new Items();
                disaster8.setName("睡袋");
                disaster8.setDescription("保暖睡袋，適合臨時安置和緊急避難使用");
                disaster8.setUnit("個");
                disaster8.setStatus(true);
                disaster8.setItemCategories(disasterCategory);
                disaster8.setUser(adminUser);
                disaster8.setUser(charity1);
                itemsRepository.save(disaster8);

                Items disaster9 = new Items();
                disaster9.setName("收音機");
                disaster9.setDescription("電池式收音機，可接收緊急廣播和天氣資訊");
                disaster9.setUnit("台");
                disaster9.setStatus(true);
                disaster9.setItemCategories(disasterCategory);
                disaster9.setUser(adminUser);
                disaster9.setUser(charity1);
                itemsRepository.save(disaster9);

                Items disaster10 = new Items();
                disaster10.setName("保暖衣物");
                disaster10.setDescription("冬季保暖衣物，適合寒流期間緊急救援使用");
                disaster10.setUnit("套");
                disaster10.setStatus(true);
                disaster10.setItemCategories(disasterCategory);
                disaster10.setUser(adminUser);
                disaster10.setUser(charity1);
                itemsRepository.save(disaster10);
            }
            
            System.out.println("物資假資料初始化完成！");
        } else {
            System.out.println("物資資料庫已有資料，跳過假資料初始化。");
        }

        // 初始化需求假資料
        if (demandsRepository.count() == 0) {
            System.out.println("正在初始化需求假資料...");
            
            // 取得慈善團體
            Users charity1 = usersRepository.findByaccount("charity");
            
            
            if (charity1 != null) {
                // 需求3：書籍需求
                Demands demand3 = new Demands();
                demand3.setTitle("兒童教育書籍需求");
                demand3.setDescription("需要適合兒童閱讀的繪本、故事書、教科書等，用於建立偏鄉兒童圖書館。");
                demand3.setStatus(Boolean.TRUE);
                demand3.setStart_date(new Date());
                Calendar cal3 = Calendar.getInstance();
                cal3.add(Calendar.DAY_OF_MONTH, 60);
                demand3.setEnd_date(cal3.getTime());
                demand3.setPerson("張志明");
                demand3.setPhone("093456789");
                demand3.setAddress("桃園市中壢區中正路200號");
                demand3.setEmail("zhang@example.com");
                demand3.setUser(charity1);
                // 查找對應的物資（兒童繪本）
                Items bookItem = itemsRepository.findAll().stream()
                    .filter(item -> "兒童繪本".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (bookItem != null) {
                    DemandItems demandItems3 = new DemandItems();
                    demandItems3.setDemands(demand3);
                    demandItems3.setItem(bookItem);
                    demandItems3.setNeededQuantity(100);
                    demandItems3.setReceivedQuantity(0);
                    demandsRepository.save(demand3);
                    demandItemsRepository.save(demandItems3);
                }
                
                // 需求4：生活用品需求
                Demands demand4 = new Demands();
                demand4.setTitle("生活用品需求");
                demand4.setDescription("需要牙刷、毛巾、肥皂、衛生紙等基本生活用品，用於支援低收入戶家庭。");
                demand4.setStatus(Boolean.TRUE);
                demand4.setStart_date(new Date());
                Calendar cal4 = Calendar.getInstance();
                cal4.add(Calendar.DAY_OF_MONTH, 20);
                demand4.setEnd_date(cal4.getTime());
                demand4.setPerson("陳美玲");
                demand4.setPhone("094567890");
                demand4.setAddress("台中市西區台灣大道一段1號");
                demand4.setEmail("chen@example.com");
                demand4.setUser(charity1);
                // 查找對應的物資（乾糧）
                Items foodItem = itemsRepository.findAll().stream()
                    .filter(item -> "乾糧".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (foodItem != null) {
                    DemandItems demandItems4 = new DemandItems();
                    demandItems4.setDemands(demand4);
                    demandItems4.setItem(foodItem);
                    demandItems4.setNeededQuantity(100);
                    demandItems4.setReceivedQuantity(0);
                    demandsRepository.save(demand4);
                    demandItemsRepository.save(demandItems4);
                }

                // 需求5：電子用品需求
                Demands demand5 = new Demands();
                demand5.setTitle("學習設備需求");
                demand5.setDescription("需要二手筆電、平板電腦等電子設備，用於幫助偏鄉學生進行線上學習。");
                demand5.setStatus(Boolean.TRUE);
                demand5.setStart_date(new Date());
                Calendar cal5 = Calendar.getInstance();
                cal5.add(Calendar.DAY_OF_MONTH, 90);
                demand5.setEnd_date(cal5.getTime());
                demand5.setPerson("劉建國");
                demand5.setPhone("095678901");
                demand5.setAddress("高雄市前金區中正路300號");
                demand5.setEmail("liu@example.com");
                demand5.setUser(charity1);
                // 查找對應的物資（教科書）
                Items bookItem2 = itemsRepository.findAll().stream()
                    .filter(item -> "教科書".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (bookItem2 != null) {
                    DemandItems demandItems5 = new DemandItems();
                    demandItems5.setDemands(demand5);
                    demandItems5.setItem(bookItem2);
                    demandItems5.setNeededQuantity(100);
                    demandItems5.setReceivedQuantity(0);
                    demandsRepository.save(demand5);
                    demandItemsRepository.save(demandItems5);
                }

                // 需求6：醫療用品需求
                Demands demand6 = new Demands();
                demand6.setTitle("醫療用品需求");
                demand6.setDescription("需要基本醫療用品如口罩、酒精、繃帶、急救包等，用於支援偏遠地區醫療站。");
                demand6.setStatus(Boolean.TRUE);
                demand6.setStart_date(new Date());
                Calendar cal6 = Calendar.getInstance();
                cal6.add(Calendar.DAY_OF_MONTH, 15);
                demand6.setEnd_date(cal6.getTime());
                demand6.setPerson("林美華");
                demand6.setPhone("096789012");
                demand6.setAddress("花蓮縣花蓮市中山路100號");
                demand6.setEmail("lin@example.com");
                demand6.setUser(charity1);
                // 查找對應的物資（急救包）
                Items medicalItem = itemsRepository.findAll().stream()
                    .filter(item -> "急救包".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (medicalItem != null) {
                    DemandItems demandItems6 = new DemandItems();
                    demandItems6.setDemands(demand6);
                    demandItems6.setItem(medicalItem);
                    demandItems6.setNeededQuantity(200);
                    demandItems6.setReceivedQuantity(0);
                    demandsRepository.save(demand6);
                    demandItemsRepository.save(demandItems6);
                }

                // 需求7：兒童玩具需求
                Demands demand7 = new Demands();
                demand7.setTitle("兒童玩具需求");
                demand7.setDescription("需要適合各年齡層的兒童玩具，用於兒童福利機構和偏鄉學校的課後活動。");
                demand7.setStatus(Boolean.TRUE);
                demand7.setStart_date(new Date());
                Calendar cal7 = Calendar.getInstance();
                cal7.add(Calendar.DAY_OF_MONTH, 45);
                demand7.setEnd_date(cal7.getTime());
                demand7.setPerson("王小明");
                demand7.setPhone("097890123");
                demand7.setAddress("台南市東區東門路200號");
                demand7.setEmail("wang@example.com");
                demand7.setUser(charity1);
                // 查找對應的物資（成人T恤）
                Items clothingItem = itemsRepository.findAll().stream()
                    .filter(item -> "成人T恤".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (clothingItem != null) {
                    DemandItems demandItems7 = new DemandItems();
                    demandItems7.setDemands(demand7);
                    demandItems7.setItem(clothingItem);
                    demandItems7.setNeededQuantity(150);
                    demandItems7.setReceivedQuantity(0);
                    demandsRepository.save(demand7);
                    demandItemsRepository.save(demandItems7);
                }

                // 需求8：環保用品需求
                Demands demand8 = new Demands();
                demand8.setTitle("環保用品需求");
                demand8.setDescription("需要環保袋、可重複使用的餐具、水壺等環保用品，用於推廣環保理念和減少一次性用品使用。");
                demand8.setStatus(Boolean.TRUE);
                demand8.setStart_date(new Date());
                Calendar cal8 = Calendar.getInstance();
                cal8.add(Calendar.DAY_OF_MONTH, 75);
                demand8.setEnd_date(cal8.getTime());
                demand8.setPerson("陳環保");
                demand8.setPhone("098901234");
                demand8.setAddress("新北市板橋區文化路300號");
                demand8.setEmail("chen@example.com");
                demand8.setUser(charity1);
                // 查找對應的物資（罐頭食品）
                Items foodItem2 = itemsRepository.findAll().stream()
                    .filter(item -> "罐頭食品".equals(item.getName()))
                    .findFirst()
                    .orElse(null);
                
                if (foodItem2 != null) {
                    DemandItems demandItems8 = new DemandItems();
                    demandItems8.setDemands(demand8);
                    demandItems8.setItem(foodItem2);
                    demandItems8.setNeededQuantity(300);
                    demandItems8.setReceivedQuantity(0);
                    demandsRepository.save(demand8);
                    demandItemsRepository.save(demandItems8);
                }

                
            }
            
            System.out.println("需求假資料初始化完成！");
        } else {
            System.out.println("需求資料庫已有資料，跳過假資料初始化。");
        }
    }
}