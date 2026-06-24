import request from "@/utils/request.js";
import { assertSuccess, getData } from "@/api/response.js";

export function get(url, config) {
    return request.get(url, config).then(assertSuccess).then(getData);
}

export function post(url, data, config) {
    return request.post(url, data, config).then(assertSuccess).then(getData);
}

export default { get, post };
