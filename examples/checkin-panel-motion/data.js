/* 脱敏演示快照：结构与真实 /api/status 一致；账号 uid、名称、手机号、头像已移除或替换，金额保留真实量级。 */
const MOCK = {
  "date": "2026-12-03",
  "serverTime": "2026-12-03T14:17:04.228Z",
  "accounts": [
    {
      "date": "2026-12-03",
      "uid": "demo-account-01",
      "name": "示例账号 A",
      "phone": "138****0001",
      "ok": true,
      "checked": true,
      "message": "今天已经签到过了",
      "streakDays": 8,
      "totalCredits": 800,
      "todayCredit": 100,
      "todayIncome": 100,
      "lifetime": {
        "granted": 2800,
        "used": 1619.11,
        "remain": 1180.89
      },
      "balance": 1180.89,
      "tokenExp": "2027-01-31",
      "localStreak": 1,
      "todayConsume": 247.6,
      "series": [
        {
          "d": "2026-11-27",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-11-28",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-11-29",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-11-30",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-12-01",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-12-02",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-12-03",
          "income": 100,
          "consume": 247.6,
          "bal": 1180.89,
          "by": {
            "Buddy 加油站签到": 100
          }
        }
      ]
    },
    {
      "date": "2026-12-03",
      "uid": "demo-account-02",
      "name": "示例账号 B",
      "phone": "139****0002",
      "ok": true,
      "checked": true,
      "message": "今天已经签到过了",
      "streakDays": 22,
      "totalCredits": 2200,
      "todayCredit": 100,
      "todayIncome": 100,
      "lifetime": {
        "granted": 5022,
        "used": 3592.66,
        "remain": 1429.34
      },
      "balance": 1429.34,
      "tokenExp": "2027-01-31",
      "localStreak": 1,
      "todayConsume": 0,
      "series": [
        {
          "d": "2026-11-27",
          "income": 106,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100,
            "成长计划奖励": 6
          }
        },
        {
          "d": "2026-11-28",
          "income": 109,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100,
            "成长计划奖励": 9
          }
        },
        {
          "d": "2026-11-29",
          "income": 150,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100,
            "成长计划奖励": 50
          }
        },
        {
          "d": "2026-11-30",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-12-01",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-12-02",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-12-03",
          "income": 100,
          "consume": 0,
          "bal": 1429.34,
          "by": {
            "Buddy 加油站签到": 100
          }
        }
      ]
    },
    {
      "date": "2026-12-03",
      "uid": "demo-account-03",
      "name": "示例账号 C",
      "phone": "136****0003",
      "ok": true,
      "checked": true,
      "message": "今天已经签到过了",
      "streakDays": 10,
      "totalCredits": 1000,
      "todayCredit": 100,
      "todayIncome": 100,
      "lifetime": {
        "granted": 3400,
        "used": 799.81,
        "remain": 2600.19
      },
      "balance": 2600.19,
      "tokenExp": "2027-01-31",
      "localStreak": 1,
      "todayConsume": 8.11,
      "series": [
        {
          "d": "2026-11-27",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-11-28",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-11-29",
          "income": 100,
          "consume": null,
          "bal": null,
          "by": {
            "Buddy 加油站签到": 100
          }
        },
        {
          "d": "2026-11-30",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-12-01",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-12-02",
          "income": 0,
          "consume": null,
          "bal": null,
          "by": {}
        },
        {
          "d": "2026-12-03",
          "income": 100,
          "consume": 8.11,
          "bal": 2600.19,
          "by": {
            "Buddy 加油站签到": 100
          }
        }
      ]
    }
  ],
  "totalBalance": 5210.42,
  "checkedCount": 3,
  "totalCount": 3,
  "stats": {
    "days": [
      {
        "d": "2026-11-27",
        "income": 106,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 100,
          "成长计划奖励": 6
        }
      },
      {
        "d": "2026-11-28",
        "income": 109,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 100,
          "成长计划奖励": 9
        }
      },
      {
        "d": "2026-11-29",
        "income": 350,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 300,
          "成长计划奖励": 50
        }
      },
      {
        "d": "2026-11-30",
        "income": 100,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 100
        }
      },
      {
        "d": "2026-12-01",
        "income": 200,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 200
        }
      },
      {
        "d": "2026-12-02",
        "income": 200,
        "consume": null,
        "bal": null,
        "by": {
          "Buddy 加油站签到": 200
        }
      },
      {
        "d": "2026-12-03",
        "income": 300,
        "consume": 255.71,
        "bal": 5210.42,
        "by": {
          "Buddy 加油站签到": 300
        }
      }
    ],
    "coverage": "2026-11-11",
    "consumeSince": "2026-12-03",
    "windowIncome": 1365,
    "windowConsume": 255.71,
    "windowNet": 1109.29,
    "incomeTotal": 1365,
    "consumeTotal": 255.71,
    "net": 1109.29,
    "todayIncome": 300,
    "todayConsume": 255.71,
    "todayNet": 44.29,
    "lifetime": {
      "granted": 11222,
      "used": 6011.58,
      "remain": 5210.42
    },
    "byReason": [
      {
        "reason": "Buddy 加油站签到",
        "amount": 1300
      },
      {
        "reason": "成长计划奖励",
        "amount": 65
      }
    ]
  }
};
