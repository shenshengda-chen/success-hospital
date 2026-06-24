import { Message } from "element-ui";
import router from "@/router";
import { clearToken } from "@/utils/storage.js";

export function isSuccess(res) {
    return res && res.data && res.data.status === 200;
}

export function getMsg(res) {
    if (!res || !res.data) {
        return "请求失败";
    }
    return res.data.msg || "请求失败";
}

export function getData(res) {
    return res && res.data ? res.data.data : null;
}

export function isJwtRejected(data) {
    return data && data.state === false && typeof data.msg === "string";
}

export function handleJwtRejected(data) {
    Message.error(data.msg || "登录已失效，请重新登录");
    clearToken();
    if (router.currentRoute.path !== "/login") {
        router.push("/login");
    }
}

export function assertSuccess(res) {
    if (isJwtRejected(res.data)) {
        handleJwtRejected(res.data);
        return Promise.reject(new Error(res.data.msg));
    }
    if (!isSuccess(res)) {
        const msg = getMsg(res);
        Message.error(msg);
        return Promise.reject(new Error(msg));
    }
    return res;
}
