echo "Run monitoring ..."

cd monitoring
docker compose up -d
echo "Monitoring started in background. Logs: docker compose logs -f"
echo "Stop: docker compose down --volumes"
