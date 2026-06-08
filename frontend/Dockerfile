# syntax=docker/dockerfile:1.7

FROM node:24-alpine

WORKDIR /workspace

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

EXPOSE 5173

HEALTHCHECK --interval=10s --timeout=5s --retries=5 \
    CMD wget -q -O - http://127.0.0.1:5173/login.html > /dev/null || exit 1

CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
