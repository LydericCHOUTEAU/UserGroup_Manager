#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Author: Nicolas Le Sommer
Version: 1.0
License: GPLv3
"""

import io
import json
from typing import final

import pycurl

# -------------------------------------------------------------------------------
# API URL
# -------------------------------------------------------------------------------
U_USER: str = "uR401"
U_PASSWORD: str = "But2R041"
G_USER: str = "gR401"
G_PASSWORD: str = "But2R041"
API_USER_URL: str = "http://localhost:8080/users/"
API_GROUP_URL: str = "http://localhost:8080/groups/"


# -------------------------------------------------------------------------------
# HTTP Response codes
# -------------------------------------------------------------------------------
@final
class HTTP_RESPONSE_CODES:
    STATUS_CODE_400: str = "Bad Request"
    STATUS_CODE_401: str = "Unauthorized"
    STATUS_CODE_403: str = "Forbidden"
    STATUS_CODE_404: str = "Not Found"
    STATUS_CODE_405: str = "Method Not Allowed"
    STATUS_CODE_409: str = "Conflict"


@final
class API_RESPONSE_CODE:
    SUCCESS: str = "success"
    FAILURE: str = "failure"
    UNAUTHORIZED_OPS: str = "unauthorized operation"
    INVALID_DATA: str = "invalid data"
    NO_DATA: str = "data does not exist"


# -------------------------------------------------------------------------------
# Validation data
# -------------------------------------------------------------------------------
group_valid_data_1 = {"gid": 0, "name": "root"}
group_valid_data_2 = {"gid": 1000, "name": "etud"}
group_invalid_data_1 = {"gid": -1, "name": "www"}
group_invalid_data_2 = {"gid": 2, "name": "!:;"}

user_valid_data_1 = {
    "uid": 0,
    "gid": 0,
    "login": "root",
    "description": "Compte administrateur",
    "password": "ytreza",
    "expiration_date": "2051-08-14",
}
user_valid_data_2 = {
    "uid": 1000,
    "gid": 1000,
    "login": "etud",
    "description": "Compte Ã©tudiant",
    "password": "azerty",
    "expiration_date": "2026-08-14",
}

user_INVALID_DATA_1 = {
    "uid": 1000,
    "gid": 2000,
    "login": "etud",
    "description": "Compte Ã©tudiant",
    "password": "azerty",
    "expiration_date": "2026-08-14",
}
user_INVALID_DATA_2 = {
    "uid": -1,
    "gid": 1000,
    "login": "!:u",
    "description": "Compte Ã©tudiant",
    "password": "azerty",
    "expiration_date": "2026-08-14",
}

# -------------------------------------------------------------------------------
# Requests
# -------------------------------------------------------------------------------
# Groups
test_group_0 = {
    "desc": "Add root group",
    "method": "POST",
    "url": API_GROUP_URL,
    "request_payload": group_valid_data_1,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}

test_group_1 = {
    "desc": "Add user group",
    "method": "POST",
    "url": API_GROUP_URL,
    "request_payload": group_valid_data_2,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}

test_group_2 = {
    "desc": "Add wrong group",
    "method": "POST",
    "url": API_GROUP_URL,
    "request_payload": group_invalid_data_1,
    "response_code": 400,
    "response_payload": API_RESPONSE_CODE.INVALID_DATA,
}

test_group_3 = {
    "desc": "Add wrong group",
    "method": "POST",
    "url": API_GROUP_URL,
    "request_payload": group_invalid_data_2,
    "response_code": 400,
    "response_payload": API_RESPONSE_CODE.INVALID_DATA,
}

test_group_4 = {
    "desc": "Add existing group",
    "method": "POST",
    "url": API_GROUP_URL,
    "request_payload": group_valid_data_2,
    "response_code": 409,
    "response_payload": API_RESPONSE_CODE.UNAUTHORIZED_OPS,
}

test_group_5 = {
    "desc": "Check if data have been inserted successfuly",
    "method": "GET",
    "url": API_GROUP_URL,
    "request_payload": None,
    "response_code": 200,
    "response_payload": [group_valid_data_1, group_valid_data_2],
}

test_group_6 = {
    "desc": "Remove group user",
    "method": "DELETE",
    "url": f"{API_GROUP_URL}1000",
    "request_payload": None,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}

test_group_7 = {
    "desc": "Remove unexisting group",
    "method": "DELETE",
    "url": f"{API_GROUP_URL}1000",
    "request_payload": None,
    "response_code": 404,
    "response_payload": API_RESPONSE_CODE.NO_DATA,
}

test_group_8 = {
    "desc": "Check if list of groups is empty",
    "method": "DELETE",
    "url": API_GROUP_URL,
    "request_payload": None,
    "response_code": 200,
    "response_payload": [],
}

test_group_9 = {
    "desc": "Check if list of groups is empty",
    "method": "GET",
    "url": API_GROUP_URL,
    "request_payload": None,
    "response_code": 200,
    "response_payload": [],
}

# users
test_user_1 = {
    "desc": "Add a new user",
    "method": "POST",
    "url": API_USER_URL,
    "request_payload": user_valid_data_1,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}
# users
test_user_2 = {
    "desc": "Add a new user",
    "method": "POST",
    "url": API_USER_URL,
    "request_payload": user_valid_data_2,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}

# data already added in test_user_1
test_user_3 = {
    "desc": "Add an user that is already present in the list",
    "method": "POST",
    "url": API_USER_URL,
    "request_payload": user_valid_data_1,
    "response_code": 409,
    "response_payload": API_RESPONSE_CODE.FAILURE,
}

# data inserted in test1 and test 2
test_user_4 = {
    "desc": "Check if users have been inserted successfuly",
    "method": "GET",
    "url": API_USER_URL,
    "request_payload": None,
    "response_code": 200,
    "response_payload": [user_valid_data_1, user_valid_data_2],
}

# unvalid data
test_user_5 = {
    "desc": "Add a unvalid user",
    "method": "POST",
    "url": API_USER_URL,
    "request_payload": user_INVALID_DATA_1,
    "response_code": 400,
    "response_payload": API_RESPONSE_CODE.INVALID_DATA,
}

test_user_6 = {
    "desc": "Add a unvalid user",
    "method": "POST",
    "url": API_USER_URL,
    "request_payload": user_INVALID_DATA_2,
    "response_code": 400,
    "response_payload": API_RESPONSE_CODE.INVALID_DATA,
}

# we try to make a post on path activities/act1
test_user_7 = {
    "desc": "Unauthorized operation",
    "method": "POST",
    "url": f"{API_USER_URL}1000",
    "request_payload": user_valid_data_1,
    "response_code": 405,
    "response_payload": API_RESPONSE_CODE.UNAUTHORIZED_OPS,
}

# we delete user 1000
test_user_8 = {
    "desc": "Remove user 1000",
    "method": "DELETE",
    "url": f"{API_USER_URL}1000",
    "request_payload": None,
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}
# we delete user 1000 again
test_user_9 = {
    "desc": "Remove an element that is not present in the file",
    "method": "DELETE",
    "url": f"{API_USER_URL}1000",
    "request_payload": "",
    "response_code": 404,
    "response_payload": API_RESPONSE_CODE.NO_DATA,
}

# we delete the list
test_user_10 = {
    "desc": "Remove all the elements",
    "method": "DELETE",
    "url": f"{API_USER_URL}",
    "request_payload": "",
    "response_code": 200,
    "response_payload": API_RESPONSE_CODE.SUCCESS,
}

requests = [
    test_group_0,
    test_group_1,
    test_group_2,
    test_group_3,
    test_group_4,
    test_group_5,
    test_user_1,
    test_user_2,
    test_user_3,
    test_user_4,
    test_user_5,
    test_user_6,
    test_user_7,
    test_user_8,
    test_user_9,
    test_user_10,
    test_group_6,
    test_group_7,
    test_group_8,
    test_group_9,
]


# ------------------------------------------------------------------------------
# Colors
# ------------------------------------------------------------------------------
@final
class bcolors:
    HEADER: str = "\033[95m"
    OKBLUE: str = "\033[94m"
    OKCYAN: str = "\033[96m"
    OKGREEN: str = "\033[92m"
    WARNING: str = "\033[93m"
    FAIL: str = "\033[91m"
    ENDC: str = "\033[0m"
    BOLD: str = "\033[1m"
    UNDERLINE: str = "\033[4m"


# -------------------------------------------------------------------------------
# functions
# -------------------------------------------------------------------------------
def check_json_body(exp: str, ret: str):
    expected = json.dumps(exp, sort_keys=True, indent=2, ensure_ascii=False)
    returned = json.dumps(ret, sort_keys=True, indent=2, ensure_ascii=False)
    return expected == returned


# -------------------------------------------------------------------------------
# HTTP request using cURL
# -------------------------------------------------------------------------------


def http_request(method: str, url: str, payload: object = None):
    buffer = io.BytesIO()
    c = pycurl.Curl()
    if "users" in url:
        c.setopt(pycurl.USERPWD, f"{U_USER}:{U_PASSWORD}")
    else:
        c.setopt(pycurl.USERPWD, f"{G_USER}:{G_PASSWORD}")

    c.setopt(c.URL, url)
    c.setopt(c.WRITEDATA, buffer)
    c.setopt(c.HTTPHEADER, ["Content-Type: application/json; charset=utf-8"])
    c.setopt(c.VERBOSE, False)  # Enables detailed request output

    if method.upper() == "POST":
        json_payload = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        c.setopt(c.POST, 1)
        c.setopt(c.POSTFIELDS, json_payload)
        c.setopt(c.POSTFIELDSIZE, len(json_payload))
    elif method.upper() == "PUT":
        json_payload = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        c.setopt(c.CUSTOMREQUEST, "PUT")
        c.setopt(c.POSTFIELDS, json_payload)
    elif method.upper() == "DELETE":
        c.setopt(c.CUSTOMREQUEST, "DELETE")
    elif method.upper() == "GET":
        pass  # Default is GET
    else:
        raise ValueError(f"Unsupported HTTP method: {method}")

    # print request
    c.setopt(pycurl.DEBUGFUNCTION, lambda t, s: print(f"DEBUG: {s.decode()}"))

    try:
        c.perform()
        status_code = c.getinfo(pycurl.RESPONSE_CODE)
        c.close()

        body = buffer.getvalue().decode("utf-8")
        # print(f"\n{method.upper()} {url}")
        # print(f"Status Code: {status_code}")
        # print("Response:", body)
        return status_code, body
    except pycurl.error as e:
        print(f"cURL error: {e}")
        return None, None


# -------------------------------------------------------------------------------
# Main
# -------------------------------------------------------------------------------

if __name__ == "__main__":
    score = 0
    request_number = len(requests)
    for req in requests:
        print(f"{bcolors.OKGREEN}{req['desc']}{bcolors.ENDC}")
        status_code, resp_body = http_request(
            req["method"], req["url"], req["request_payload"]
        )
        if status_code == req["response_code"]:
            score = score + 1
            if req["method"] == "GET":
                try:
                    resp_body = json.loads(resp_body)
                    body_check = check_json_body(req["response_payload"], resp_body)
                    print(
                        f"{bcolors.OKBLUE}Request: {req['method']} {req['url']} -> Response code:{status_code}, body valid: {body_check} {bcolors.ENDC}"
                    )
                except json.JSONDecodeError:
                    print(
                        f"{bcolors.FAIL}Request: {req['method']} {req['url']} -> JSON parsing error"
                    )
                    pass

        else:
            print(
                f"{bcolors.FAIL}Request: {req['method']} {req['url']} -> Expected status code: {req['response_code']}, returned status code: {status_code} {bcolors.ENDC}"
            )
    print(f"\n{bcolors.OKGREEN} Score={score}/{request_number}{bcolors.ENDC}")