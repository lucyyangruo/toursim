#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="${ROOT_DIR}/logs"
JAVA_HOME_VALUE="${JAVA_HOME:-/opt/homebrew/opt/openjdk@17}"
PROFILE="${PROFILE:-dev}"
DISCOVERY_IP="${DISCOVERY_IP:-192.168.10.123}"
PREFERRED_NETWORKS="${PREFERRED_NETWORKS:-192.168.10}"

NACOS_IP="${NACOS_IP:-183.201.231.23}"
MYSQL_IP="${MYSQL_IP:-183.201.222.122}"
B2B_DB_URL="${B2B_DB_URL:-jdbc:mysql://${MYSQL_IP}:13306/cm_tourism_business?characterEncoding=UTF-8&useUnicode=true&useSSL=false&tinyInt1isBit=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai}"
B2B_DB_USERNAME="${B2B_DB_USERNAME:-root}"
B2B_DB_PASSWORD="${B2B_DB_PASSWORD:-LiFeiHu990712_}"

JAVA_PROXY_OPTS=(
  "-Djava.net.useSystemProxies=false"
  "-Dhttp.proxyHost="
  "-Dhttps.proxyHost="
  "-DsocksProxyHost="
  "-Dhttp.nonProxyHosts=localhost|127.*|10.*|172.16.*|172.30.*|192.168.*|183.201.*|*.local"
)

DISCOVERY_OPTS=(
  "--spring.cloud.nacos.discovery.ip=${DISCOVERY_IP}"
  "--spring.cloud.inetutils.preferred-networks=${PREFERRED_NETWORKS}"
  "--spring.cloud.inetutils.ignored-interfaces=utun.*,tun.*,tap.*,ppp.*,gif.*,stf.*,bridge.*"
)

export NO_PROXY="localhost,127.0.0.1,::1,*.local,${NACOS_IP},${MYSQL_IP},${DISCOVERY_IP}"
export no_proxy="${NO_PROXY}"
unset HTTP_PROXY HTTPS_PROXY ALL_PROXY http_proxy https_proxy all_proxy

mkdir -p "${LOG_DIR}"

usage() {
  cat <<EOF
Usage: $(basename "$0") <start|stop|restart|status|logs> [system|b2b|gateway|all]

Examples:
  DISCOVERY_IP=192.168.10.123 $(basename "$0") start all
  $(basename "$0") status
  $(basename "$0") logs b2b
  $(basename "$0") stop all
EOF
}

service_dir() {
  case "$1" in
    system) echo "${ROOT_DIR}/cm-server-cloud/cm-cloud-system" ;;
    b2b) echo "${ROOT_DIR}/cm-server-cloud/cm-cloud-b2b" ;;
    gateway) echo "${ROOT_DIR}/cm-server-cloud/cm-cloud-gateway" ;;
    *) echo "Unknown service: $1" >&2; exit 1 ;;
  esac
}

service_port() {
  case "$1" in
    system) echo "8001" ;;
    b2b) echo "7015" ;;
    gateway) echo "9991" ;;
    *) echo "Unknown service: $1" >&2; exit 1 ;;
  esac
}

service_jar() {
  case "$1" in
    system) echo "target/cm-cloud-system-3.7.0.jar" ;;
    b2b) echo "target/cm-cloud-b2b-3.7.0.jar" ;;
    gateway) echo "target/cm-cloud-gateway-3.7.0.jar" ;;
    *) echo "Unknown service: $1" >&2; exit 1 ;;
  esac
}

service_log() {
  echo "${LOG_DIR}/cm-$1.log"
}

service_pid() {
  echo "${LOG_DIR}/cm-$1.pid"
}

service_args() {
  case "$1" in
    system|gateway)
      printf '%s\n' "--spring.profiles.active=${PROFILE}"
      printf '%s\n' "${DISCOVERY_OPTS[@]}"
      ;;
    b2b)
      printf '%s\n' "--spring.profiles.active=${PROFILE}"
      printf '%s\n' "--mybatis-plus.mapper-locations=classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml"
      printf '%s\n' "--spring.datasource.dynamic.primary=master"
      printf '%s\n' "--spring.datasource.dynamic.datasource.master.url=${B2B_DB_URL}"
      printf '%s\n' "--spring.datasource.dynamic.datasource.master.username=${B2B_DB_USERNAME}"
      printf '%s\n' "--spring.datasource.dynamic.datasource.master.password=${B2B_DB_PASSWORD}"
      printf '%s\n' "--spring.datasource.dynamic.datasource.master.driver-class-name=com.mysql.cj.jdbc.Driver"
      printf '%s\n' "${DISCOVERY_OPTS[@]}"
      ;;
  esac
}

pid_is_running() {
  local pid_file="$1"
  [[ -f "${pid_file}" ]] && kill -0 "$(cat "${pid_file}")" >/dev/null 2>&1
}

start_service() {
  local name="$1"
  local dir jar pid_file log_file port
  local extra_args=()
  dir="$(service_dir "${name}")"
  jar="$(service_jar "${name}")"
  pid_file="$(service_pid "${name}")"
  log_file="$(service_log "${name}")"
  port="$(service_port "${name}")"
  mapfile -t extra_args < <(service_args "${name}")

  if pid_is_running "${pid_file}"; then
    echo "${name} already running, pid=$(cat "${pid_file}")"
    return
  fi

  if [[ ! -f "${dir}/${jar}" ]]; then
    echo "Missing jar: ${dir}/${jar}" >&2
    echo "Build it first from ${ROOT_DIR}: JAVA_HOME=${JAVA_HOME_VALUE} mvn package -pl cm-server-cloud/cm-cloud-${name} -DskipTests -P ${PROFILE}" >&2
    exit 1
  fi

  echo "Starting ${name} on port ${port}, discovery ip ${DISCOVERY_IP}"
  (
    cd "${dir}"
    nohup env JAVA_HOME="${JAVA_HOME_VALUE}" "${JAVA_HOME_VALUE}/bin/java" \
      "${JAVA_PROXY_OPTS[@]}" \
      -jar "${jar}" \
      "${extra_args[@]}" \
      > "${log_file}" 2>&1 &
    echo $! > "${pid_file}"
  )
  echo "${name} pid=$(cat "${pid_file}"), log=${log_file}"
}

stop_service() {
  local name="$1"
  local pid_file
  pid_file="$(service_pid "${name}")"
  if pid_is_running "${pid_file}"; then
    echo "Stopping ${name}, pid=$(cat "${pid_file}")"
    kill "$(cat "${pid_file}")"
  else
    echo "${name} is not running"
  fi
}

status_service() {
  local name="$1"
  local pid_file port
  pid_file="$(service_pid "${name}")"
  port="$(service_port "${name}")"
  if pid_is_running "${pid_file}"; then
    echo "${name}: running, pid=$(cat "${pid_file}"), port=${port}"
  else
    echo "${name}: not running, port=${port}"
  fi
  lsof -nP -iTCP:"${port}" -sTCP:LISTEN 2>/dev/null || true
}

logs_service() {
  local name="$1"
  tail -F "$(service_log "${name}")"
}

expand_target() {
  local target="${1:-all}"
  if [[ "${target}" == "all" ]]; then
    echo "system b2b gateway"
  else
    echo "${target}"
  fi
}

cmd="${1:-}"
target="${2:-all}"

if [[ -z "${cmd}" ]]; then
  usage
  exit 1
fi

case "${cmd}" in
  start)
    for svc in $(expand_target "${target}"); do
      start_service "${svc}"
      sleep 3
    done
    ;;
  stop)
    for svc in $(expand_target "${target}" | awk '{ for (i=NF; i>=1; i--) print $i }'); do
      stop_service "${svc}"
    done
    ;;
  restart)
    "$0" stop "${target}"
    sleep 3
    "$0" start "${target}"
    ;;
  status)
    for svc in $(expand_target "${target}"); do
      status_service "${svc}"
    done
    ;;
  logs)
    if [[ "${target}" == "all" ]]; then
      echo "Choose one service for logs: system, b2b, gateway" >&2
      exit 1
    fi
    logs_service "${target}"
    ;;
  *)
    usage
    exit 1
    ;;
esac
