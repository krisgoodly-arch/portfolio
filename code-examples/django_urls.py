from django.contrib import admin
from django.urls import include, path
from rest_framework.routers import DefaultRouter
from crm_app.views import ClientViewSet, DealViewSet

router = DefaultRouter()
router.register("clients", ClientViewSet, basename="client")
router.register("deals", DealViewSet, basename="deal")

urlpatterns = [
    path("admin/", admin.site.urls),
    path("api/v1/", include(router.urls)),
]
