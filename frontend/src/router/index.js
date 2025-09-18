import { createRouter, createWebHistory } from "vue-router";
import HomeView from "@/views/frontend/HomeView.vue";
import AdminLayout from "@/layouts/AdminLayout.vue";
import Dashboard from "@/views/admin/Dashboard.vue";
import ItemsList from "@/views/admin/ItemsList.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import EventList from "@/views/admin/EventList.vue";
import EventAdd from "@/components/event/AddEventModal.vue";
import ReviewDemandDonation from "@/views/admin/ReviewDemandDonation.vue";
import Distribution from "@/views/admin/Distribution.vue";
import EventUpdate from "@/views/admin/EventUpdate.vue";
import DemandList from "@/views/admin/DemandList.vue";
import VolunteerRecruitments from "@/views/admin/VolunteerRecruitments.vue";
import Login from "@/views/Login.vue";
import OtherDonations from "@/views/frontend/OtherDonations.vue";
import DemandDonation from "@/views/frontend/DemandDonation.vue";
import DonationsSubmission from "@/views/frontend/DonationsSubmission.vue";
import DonationManagement from "@/views/frontend/DonationManagement.vue";
import UserEventList from "@/views/user/userEventList.vue";
import Error403 from "@/views/Error403.vue";
import UserVolunteerList from "@/views/user/UserVolunteerList.vue";
import VolunteerAndEventList from "@/views/user/VolunteerAndEventList.vue";
import CharityRegistration from "@/components/auth/CharityRegistration.vue";
import UserRegistration from "@/components/auth/UserRegistration.vue";
import CharityProfile from "@/views/user/CharityProfile.vue";
import EventDetail from "@/views/user/EventDetail.vue";
import VolunteerDetail from "@/views/user/VolunteerDetail.vue";
import DemandDonationNew from "@/views/frontend/DemandDonationNew.vue";
import Demand from "@/views/frontend/Demand.vue";
import StyleExample from "@/components/examples/StyleExample.vue";
import EventParticipants from "@/views/admin/EventParticipants.vue";
import DisasterInfoManagement from "@/views/admin/DisasterManagement.vue";
import UserProfile from "@/views/frontend/UserProfile.vue";
import Coupon from "@/views/admin/Coupon.vue";
import SuperAdminLayout from "@/layouts/SuperAdminLayout.vue";
import Level from "@/views/admin/Level.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      name: "user-layout",
      component: UserLayout,
      children: [
        {
          path: "",
          name: "home",
          component: HomeView,
          meta: { requiresAuth: false }, // 公開頁面
        },
        {
          path: "demand",
          name: "demand",
          component: Demand,
          meta: { requiresAuth: false }, // 公開頁面
        },
        {
          path: "otherDonations",
          name: "otherDonations",
          component: OtherDonations,
          meta: { requiresAuth: false }, // 公開頁面
        },

        {
          path: "demandDonation",
          name: "demand-donation",
          component: DemandDonation,
          meta: { requiresAuth: true, requiresUser: true, restrictAdmin: true }, // 僅限一般用戶
        },
        {
          path: "DemandDonationNew/:demandId",
          name: "DemandDonationNew",
          component: DemandDonationNew,
          meta: { requiresAuth: true, requiresUser: true, restrictAdmin: true }, // 僅限一般用戶
        },
        {
          path: "otherDonations",
          name: "otherDonations",
          component: OtherDonations,
          meta: { requiresAuth: true, requiresUser: true, restrictAdmin: true }, // 僅限一般用戶
        },
        {
          path: "donationManagement",
          name: "donationManagement",
          component: DonationManagement,
          meta: { requiresAuth: true, requiresUser: true, restrictAdmin: true }, // 僅限一般用戶
        },
        {
          path: "user/event/list",
          name: "user-event-list",
          component: UserEventList,
        },
        {
          path: "user/volunteer/list",
          name: "user-volunteer-list",
          component: UserVolunteerList,
        },
        {
          path: "user/activities",
          name: "user-activities",
          component: VolunteerAndEventList,
        },
        {
          path: "event/:id",
          name: "event-detail",
          component: EventDetail,
          props: true,
        },
        {
          path: "volunteer/:id",
          name: "volunteer-detail",
          component: VolunteerDetail,
          props: true,
        },
        {
          path: "/user/profile/:id",
          name: "userProfile",
          component: UserProfile,
          props: true,
        },
      ],
    },
    {
      path: "/admin",
      name: "admin-layout",
      component: AdminLayout,
      redirect: "/admin/dashboard",
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        {
          path: "dashboard",
          name: "admin-dashboard",
          component: Dashboard,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "items",
          name: "admin-items-list",
          component: ItemsList,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "event/list",
          name: "admin-event-list",
          component: EventList,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "update/:id",
          name: "admin-event-update",
          component: EventUpdate,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "event/add",
          name: "admin-event-add",
          component: EventAdd,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "review",
          name: "review-demand-donation",
          component: ReviewDemandDonation,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "distribution",
          name: "distribution",
          component: Distribution,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "demand",
          name: "demand-list",
          component: DemandList,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "volunteerrecruitments/list",
          name: "volunteer-recruitments-list",
          component: VolunteerRecruitments,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "charity/profile",
          name: "charity-profile",
          component: CharityProfile,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "event/:eventId/participants",
          name: "admin-event-participants",
          component: EventParticipants,
          props: true,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "disasterInfoManagement",
          name: "disasterInfoManagement",
          component: DisasterInfoManagement,
          meta: { requiresAuth: true, requiresAdmin: true },
        }
      ],
    },
    {
      path: "/superadmin",
      name: "superadmin-layout",
      component: SuperAdminLayout,
      meta: { requiresAuth: true, requiresSuperAdmin: true },
      children: [
        {
          path: "coupon",
          name: "coupon",
          component: Coupon,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
        {
          path: "level",
          name: "level",
          component: Level,
          meta: { requiresAuth: true, requiresAdmin: true },
        },
      ],
    },
    {
      path: "/login",
      name: "login",
      component: Login,
    },
    {
      path: "/403",
      name: "error-403",
      component: Error403,
    },
    {
      path: "/charity/register",
      name: "charity-register",
      component: CharityRegistration,
    },
    {
      path: "/user/register",
      name: "user-register",
      component: UserRegistration,
    },
    {
      path: "/style-example",
      name: "style-example",
      component: StyleExample,
    },
  ],
});

// 全局前置守衛
router.beforeEach((to, from, next) => {
  // 檢查是否需要驗證
  if (to.matched.some((record) => record.meta.requiresAuth)) {
    // 檢查是否有 JWT token
    const token = localStorage.getItem("jwt_token");
    const userRole = localStorage.getItem("user_role");

    if (!token) {
      // 沒有 token，跳轉到登入頁面
      next({
        path: "/login",
        query: { redirect: to.fullPath }, // 保存原本要去的路徑
      });
      return;
    }

    // 檢查是否需要超級管理員權限
    if (to.matched.some((record) => record.meta.requiresSuperAdmin)) {
      if (userRole !== "ADMIN") {
        // 權限不足，跳轉到登入頁面
        next({
          path: "/login",
          query: { redirect: to.fullPath },
        });
        return;
      }
    }

    // 檢查是否需要管理員權限
    if (to.matched.some((record) => record.meta.requiresAdmin)) {
      if (userRole !== "ADMIN" && userRole !== "CHARITY") {
        // 權限不足，跳轉到登入頁面
        next({
          path: "/login",
          query: { redirect: to.fullPath },
        });
        return;
      }
    }

    // 檢查是否需要用戶權限（前台功能）
    if (to.matched.some((record) => record.meta.requiresUser)) {
      if (userRole !== "USER") {
        // 權限不足，跳轉到登入頁面
        next({
          path: "/login",
          query: { redirect: to.fullPath },
        });
        return;
      }
    }

    // 檢查是否需要慈善團體權限
    if (to.matched.some((record) => record.meta.requiresCharity)) {
      if (userRole !== "CHARITY") {
        // 權限不足，跳轉到登入頁面
        next({
          path: "/login",
          query: { redirect: to.fullPath },
        });
        return;
      }
    }

    // 檢查是否限制管理員訪問（前台個人功能）
    if (to.matched.some((record) => record.meta.restrictAdmin)) {
      if (userRole === "ADMIN") {
        // 超級管理員不能訪問前台個人功能，跳轉到超級管理後台
        next("/superadmin/dashboard");
        return;
      } else if (userRole === "CHARITY") {
        // 慈善團體不能訪問前台個人功能，跳轉到管理後台
        next("/admin/dashboard");
        return;
      }
    }
  }

  // 如果已經登入但要去登入頁面，重導向到適當的頁面
  if (to.path === "/login") {
    const token = localStorage.getItem("jwt_token");
    const userRole = localStorage.getItem("user_role");

    if (token) {
      if (userRole === "ADMIN") {
        next("/superadmin/dashboard");
        return;
      } else if (userRole === "CHARITY") {
        next("/admin/dashboard");
        return;
      } else {
        next("/");
        return;
      }
    }
  }

  next();
});

export default router;
