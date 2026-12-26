from django.db.models import Sum
from rest_framework import viewsets
from rest_framework.decorators import action
from rest_framework.response import Response
from .models import Client, Deal
from .serializers import ClientSerializer, DealSerializer


class ClientViewSet(viewsets.ModelViewSet):
    queryset = Client.objects.prefetch_related("deals").order_by("-created_at")
    serializer_class = ClientSerializer


class DealViewSet(viewsets.ModelViewSet):
    queryset = Deal.objects.select_related("client").order_by("-updated_at")
    serializer_class = DealSerializer

    def get_queryset(self):
        qs = super().get_queryset()
        stage = self.request.query_params.get("stage")
        return qs.filter(stage=stage) if stage else qs

    @action(detail=False, methods=["get"])
    def summary(self, request):
        totals = Deal.objects.values("stage").annotate(total=Sum("amount"))
        return Response({"pipeline": list(totals)})
