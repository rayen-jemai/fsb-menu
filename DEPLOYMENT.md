# Production Deployment Guide — NutriTrack

This guide covers deploying **NutriTrack** (`meal-catalogue.war`) to a production Linux VPS (Ubuntu 22.04/24.04) with **Apache Tomcat 9**, **PostgreSQL 16**, **Nginx**, and **Let's Encrypt HTTPS**, as well as an alternative PaaS deployment using the included `Dockerfile`.

---

## Option A: Linux VPS (Ubuntu + OpenJDK 11 + Tomcat 9 + PostgreSQL + Nginx)

### 1. Install System Packages
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y openjdk-11-jdk postgresql postgresql-contrib nginx certbot python3-certbot-nginx ufw
```

### 2. Provision PostgreSQL Database
```bash
sudo -u postgres psql
```
Inside `psql`:
```sql
CREATE USER nutri WITH PASSWORD 'REPLACE_WITH_STRONG_PASSWORD';
CREATE DATABASE nutritrack OWNER nutri ENCODING 'UTF8';
\q
```

### 3. Install & Configure Apache Tomcat 9
```bash
sudo useradd -m -U -d /opt/tomcat -s /bin/false tomcat
cd /tmp
wget https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.89/bin/apache-tomcat-9.0.89.tar.gz
sudo tar -xzf apache-tomcat-9.0.89.tar.gz -C /opt/tomcat --strip-components=1
sudo chown -R tomcat:tomcat /opt/tomcat
sudo chmod -R u+x /opt/tomcat/bin
```

Create `/opt/tomcat/bin/setenv.sh` with your production environment variables:
```bash
sudo tee /opt/tomcat/bin/setenv.sh > /dev/null <<'EOF'
export CATALINA_OPTS="-Dfile.encoding=UTF-8 -Xms512m -Xmx1024m -Djava.awt.headless=true"
export DB_MODE="postgresql"
export DB_URL="jdbc:postgresql://localhost:5432/nutritrack"
export DB_USER="nutri"
export DB_PASSWORD="REPLACE_WITH_STRONG_PASSWORD"
export DB_POOL_SIZE="15"
export SEED_ADMIN_PASSWORD="REPLACE_WITH_ADMIN_PASSWORD"
EOF
sudo chown tomcat:tomcat /opt/tomcat/bin/setenv.sh
sudo chmod 700 /opt/tomcat/bin/setenv.sh
```

Create a `systemd` service `/etc/systemd/system/tomcat9.service`:
```ini
[Unit]
Description=Apache Tomcat 9 - NutriTrack
After=network.target postgresql.service

[Service]
Type=forking
User=tomcat
Group=tomcat
Environment="JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64"
Environment="CATALINA_PID=/opt/tomcat/temp/tomcat.pid"
Environment="CATALINA_HOME=/opt/tomcat"
Environment="CATALINA_BASE=/opt/tomcat"
ExecStart=/opt/tomcat/bin/startup.sh
ExecStop=/opt/tomcat/bin/shutdown.sh
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

### 4. Deploy the WAR
Build locally with `mvn clean package`, then copy `target/meal-catalogue.war` to `/opt/tomcat/webapps/ROOT.war`:
```bash
sudo rm -rf /opt/tomcat/webapps/ROOT*
sudo cp meal-catalogue.war /opt/tomcat/webapps/ROOT.war
sudo chown tomcat:tomcat /opt/tomcat/webapps/ROOT.war
sudo systemctl daemon-reload
sudo systemctl enable --now tomcat9
```
On first startup, `AppInitListener` automatically creates the PostgreSQL schema and seeds the initial meals and admin/user accounts.

### 5. Configure Nginx Reverse Proxy + Let's Encrypt SSL
Create `/etc/nginx/sites-available/nutritrack`:
```nginx
server {
    listen 80;
    server_name nutritrack.example.com;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```
Enable the site, configure firewall, and issue an SSL certificate:
```bash
sudo ln -s /etc/nginx/sites-available/nutritrack /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
sudo ufw allow 'Nginx Full'
sudo ufw allow OpenSSH
sudo ufw enable
sudo certbot --nginx -d nutritrack.example.com
```

---

## Option B: PaaS Deployment (Render / Railway via Dockerfile)

1. Push this repository to GitHub/GitLab.
2. Create a managed **PostgreSQL** database on Render or Railway.
3. Create a new **Web Service** from your repository using the included `Dockerfile`.
4. Set the following environment variables in the PaaS dashboard:
   - `DB_MODE=postgresql`
   - `DB_URL=jdbc:postgresql://<host>:<port>/<database>`
   - `DB_USER=<db_user>`
   - `DB_PASSWORD=<db_password>`
   - `SEED_ADMIN_PASSWORD=<strong_admin_password>`
5. Deploy! The container exposes port `8080` and serves NutriTrack at `/`.

---

## Production Hardening & Operations Checklist

- [ ] **Change default passwords immediately** after first login (`admin` and `etudiant`), or set `SEED_ADMIN_PASSWORD` before first boot.
- [ ] **Automated PostgreSQL Backups:** Schedule daily `pg_dump` cron jobs:
  ```bash
  0 2 * * * pg_dump -U nutri nutritrack | gzip > /var/backups/nutritrack_$(date +\%F).sql.gz
  ```
- [ ] **Tomcat Hardening:**
  - Remove default Tomcat apps (`docs`, `examples`, `manager`, `host-manager`).
  - Keep `setenv.sh` permissions at `700` owned by `tomcat`.
  - Bind Tomcat HTTP connector to `127.0.0.1` (`address="127.0.0.1"`) in `server.xml` so all external traffic passes through Nginx HTTPS.
- [ ] **Log Monitoring:** Monitor `/opt/tomcat/logs/catalina.out` and Nginx `/var/log/nginx/error.log`.
- [ ] **Rotate Secrets:** Periodically rotate `DB_PASSWORD` and update `setenv.sh` + `systemctl restart tomcat9`.
