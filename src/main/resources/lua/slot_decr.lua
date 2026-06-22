local v = redis.call('GET', KEYS[1])
if not v then
    return -1
end
if tonumber(v) <= 0 then
    return 0
end
redis.call('DECR', KEYS[1])
return 1
