from rest_framework import serializers
from .models import Client, Deal


class DealSerializer(serializers.ModelSerializer):
    class Meta:
        model = Deal
        fields = ["id", "client", "title", "amount", "stage", "idempotency_key", "updated_at"]


class ClientSerializer(serializers.ModelSerializer):
    deals = DealSerializer(many=True, read_only=True)

    class Meta:
        model = Client
        fields = ["id", "name", "email", "company", "created_at", "deals"]
