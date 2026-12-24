FROM cubejs/cube:latest

WORKDIR /cube/conf
  
  # Copy your existing Cube.js data models
COPY ./model/ /cube/conf/model/
  
  # Production configuration
ENV NODE_ENV=production \
CUBEJS_DEV_MODE=false \
CUBEJS_SCHEMA_PATH=model \
CUBEJS_DB_TYPE=postgres \
CUBEJS_DB_HOST=dpg-dcm4ei6gekts738cfqh0-a \
CUBEJS_DB_PORT=5432 \
CUBEJS_DB_NAME=memorydb_ql13 \
CUBEJS_DB_USER=abheysaini
  
  # Cube.js API port
EXPOSE 4000