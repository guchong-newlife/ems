#!/usr/bin/env python3
"""
EMS Seed Data Generator
Generates 3000 employee records with departments, performance reviews, and salary records.
Outputs SQL files for MySQL and JS files for MongoDB.
"""

import sys
import io
import random
import json
from datetime import datetime, timedelta, date
from pathlib import Path

# Fix Windows console encoding
if sys.platform == 'win32':
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

# ============================================
# Configuration
# ============================================
TOTAL_EMPLOYEES = 3000
OUTPUT_DIR = Path(__file__).parent

# 5 cities with distribution
CITIES = ["北京", "上海", "深圳", "杭州", "成都"]
CITY_WEIGHTS = [0.40, 0.25, 0.15, 0.12, 0.08]

# Job levels with pyramid distribution
JOB_LEVELS = {
    "P3": 0.12, "P4": 0.20, "P5": 0.22, "P6": 0.18,
    "P7": 0.12, "P8": 0.08, "P9": 0.04,
    "P10": 0.02, "P11": 0.01, "P12": 0.01,
}

# Salary ranges by job level (monthly, RMB)
SALARY_RANGES = {
    "P3": (5000, 8000), "P4": (8000, 12000), "P5": (12000, 18000),
    "P6": (18000, 25000), "P7": (25000, 35000), "P8": (35000, 50000),
    "P9": (50000, 70000), "P10": (70000, 100000),
    "P11": (100000, 150000), "P12": (150000, 250000),
}

# Chinese surnames and given names for realistic name generation
SURNAMES = [
    "李", "王", "张", "刘", "陈", "杨", "赵", "黄", "周", "吴",
    "徐", "孙", "胡", "朱", "高", "林", "何", "郭", "马", "罗",
    "梁", "宋", "郑", "谢", "韩", "唐", "冯", "于", "董", "萧",
    "程", "曹", "袁", "邓", "许", "傅", "沈", "曾", "彭", "吕",
    "苏", "卢", "蒋", "蔡", "贾", "丁", "魏", "薛", "叶", "阎",
    "余", "潘", "杜", "戴", "夏", "钟", "汪", "田", "任", "姜",
    "范", "方", "石", "姚", "谭", "廖", "邹", "熊", "金", "陆",
    "郝", "孔", "白", "崔", "康", "毛", "邱", "秦", "江", "史",
    "顾", "侯", "邵", "孟", "龙", "万", "段", "雷", "钱", "汤",
]

GIVEN_NAMES_MALE = [
    "伟", "强", "磊", "军", "勇", "杰", "涛", "明", "超", "华",
    "鹏", "飞", "斌", "宇", "浩", "波", "辉", "刚", "健", "峰",
    "志伟", "志强", "志明", "文博", "文杰", "子涵", "子轩", "浩然",
    "博文", "俊杰", "思远", "逸飞", "天宇", "嘉诚", "铭泽", "睿",
]

GIVEN_NAMES_FEMALE = [
    "芳", "敏", "静", "丽", "婷", "雪", "娟", "艳", "玲", "霞",
    "秀英", "秀兰", "桂英", "海燕", "玉兰", "淑珍", "秀云",
    "诗涵", "欣怡", "梓涵", "雨桐", "佳琪", "思涵", "梦瑶",
    "若曦", "紫萱", "晓彤", "悦然", "清雅", "婉清", "语嫣",
]

SCHOOLS = [
    "清华大学", "北京大学", "复旦大学", "上海交通大学", "浙江大学",
    "南京大学", "武汉大学", "华中科技大学", "中山大学", "哈尔滨工业大学",
    "西安交通大学", "同济大学", "北京航空航天大学", "中国人民大学", "南开大学",
    "天津大学", "山东大学", "中南大学", "厦门大学", "四川大学",
]

MAJORS = [
    "计算机科学与技术", "软件工程", "信息管理与信息系统", "电子信息工程",
    "通信工程", "自动化", "数学与应用数学", "统计学", "金融学",
    "会计学", "人力资源管理", "市场营销", "工商管理", "法学",
    "英语", "新闻传播学", "工业设计", "视觉传达",
]

EDUCATION_WEIGHTS = {"本科": 0.55, "硕士": 0.30, "博士": 0.08, "大专": 0.05, "高中": 0.02}
MARITAL_WEIGHTS = {"未婚": 0.45, "已婚": 0.48, "离异": 0.06, "丧偶": 0.01}

# ============================================
# Department Structure
# ============================================
FIRST_LEVEL_DEPTS = [
    ("总裁办", "CEO"),
    ("技术研发中心", "TECH"),
    ("市场营销部", "MKT"),
    ("人力资源部", "HR"),
    ("财务管理部", "FIN"),
    ("产品设计部", "PD"),
    ("运营管理部", "OPS"),
    ("客户服务部", "CS"),
]

SECOND_LEVEL_DEPTS = {
    "总裁办": [("行政办公室", "ADMIN"), ("战略规划部", "STRATEGY"), ("法务合规部", "LEGAL"), ("内部审计部", "AUDIT")],
    "技术研发中心": [("前端开发部", "FE"), ("后端开发部", "BE"), ("数据平台部", "DATA"), ("质量保障部", "QA"), ("基础架构部", "INFRA")],
    "市场营销部": [("品牌推广部", "BRAND"), ("渠道销售部", "SALES"), ("市场研究部", "RESEARCH"), ("数字营销部", "DIGITAL")],
    "人力资源部": [("招聘培训部", "RECRUIT"), ("薪酬福利部", "C&B"), ("员工关系部", "ER"), ("组织发展部", "OD")],
    "财务管理部": [("会计核算部", "ACCT"), ("预算管理部", "BUDGET"), ("税务管理部", "TAX"), ("资金管理部", "TREASURY")],
    "产品设计部": [("产品规划部", "PLAN"), ("用户体验部", "UX"), ("视觉设计部", "VISUAL")],
    "运营管理部": [("商务运营部", "BIZ"), ("供应链管理部", "SCM"), ("资产管理部", "ASSET")],
    "客户服务部": [("客服中心", "CALL"), ("技术支持部", "SUPPORT"), ("客户成功部", "SUCCESS")],
}

THIRD_LEVEL_DEPTS = {
    "前端开发部": [("Web开发组", "FE_WEB"), ("移动开发组", "FE_MOBILE")],
    "后端开发部": [("核心服务组", "BE_CORE"), ("中间件组", "BE_MID"), ("API网关组", "BE_API")],
    "数据平台部": [("数据仓库组", "DP_DW"), ("数据分析组", "DP_DA"), ("AI算法组", "DP_AI")],
    "质量保障部": [("功能测试组", "QA_FUNC"), ("自动化测试组", "QA_AUTO")],
    "基础架构部": [("运维组", "INF_DEVOPS"), ("安全组", "INF_SEC")],
    "品牌推广部": [("品牌策划组", "BD_PLAN"), ("公关传播组", "BD_PR")],
    "渠道销售部": [("大客户组", "CH_KA"), ("渠道拓展组", "CH_EXT")],
    "招聘培训部": [("招聘组", "HR_REC"), ("培训组", "HR_TRAIN")],
    "会计核算部": [("成本核算组", "FIN_COST"), ("收入核算组", "FIN_REV")],
    "商务运营部": [("商务拓展组", "BIZ_BD"), ("运营分析组", "BIZ_OPA")],
    "客服中心": [("VIP客服组", "CS_VIP"), ("投诉处理组", "CS_COMP")],
}

# Additional third-level departments for remaining second-level depts
for dept in ["战略规划部", "法务合规部", "内部审计部", "市场研究部", "数字营销部",
             "薪酬福利部", "员工关系部", "组织发展部", "预算管理部", "税务管理部",
             "资金管理部", "产品规划部", "用户体验部", "视觉设计部", "供应链管理部",
             "资产管理部", "技术支持部", "客户成功部", "行政办公室"]:
    THIRD_LEVEL_DEPTS[dept] = [(f"{dept}一组", f"{dept[:2]}_G1"),
                               (f"{dept}二组", f"{dept[:2]}_G2")]


def generate_departments():
    """Generate department tree and return flat list with IDs."""
    depts = []
    dept_id = 1
    id_map = {}

    # First-level (8)
    for name, code in FIRST_LEVEL_DEPTS:
        depts.append({
            "id": dept_id, "name": name, "code": code,
            "parent_id": None, "level": 1, "sort_order": dept_id,
        })
        id_map[name] = dept_id
        dept_id += 1

    # Second-level (30)
    for parent_name, children in SECOND_LEVEL_DEPTS.items():
        for name, code in children:
            depts.append({
                "id": dept_id, "name": name, "code": code,
                "parent_id": id_map[parent_name], "level": 2, "sort_order": dept_id,
            })
            id_map[name] = dept_id
            dept_id += 1

    # Third-level (50)
    for parent_name, children in THIRD_LEVEL_DEPTS.items():
        if parent_name in id_map:
            for name, code in children:
                depts.append({
                    "id": dept_id, "name": name, "code": code,
                    "parent_id": id_map[parent_name], "level": 3, "sort_order": dept_id,
                })
                id_map[name] = dept_id
                dept_id += 1

    return depts, id_map


def random_name():
    """Generate a random Chinese name."""
    surname = random.choice(SURNAMES)
    if random.random() < 0.55:
        given = random.choice(GIVEN_NAMES_MALE)
    else:
        given = random.choice(GIVEN_NAMES_FEMALE)
    return surname + given


def random_phone():
    """Generate a random Chinese phone number."""
    prefixes = ["138", "139", "150", "151", "152", "158", "159",
                "186", "187", "188", "189", "135", "136", "137"]
    return random.choice(prefixes) + ''.join(random.choices("0123456789", k=8))


def random_email(name):
    """Generate email from name."""
    domains = ["ems.com", "company.cn", "enterprise.com"]
    import re
    # Use pinyin-like initials
    return f"emp{random.randint(1000, 9999)}@{random.choice(domains)}"


def random_job_level():
    """Pick a job level based on pyramid distribution."""
    return random.choices(
        list(JOB_LEVELS.keys()),
        weights=list(JOB_LEVELS.values()),
        k=1
    )[0]


def random_salary_range(level):
    """Get salary range for a job level."""
    lo, hi = SALARY_RANGES[level]
    return round(random.uniform(lo, hi), -2)  # Round to nearest 100


def generate_employees(num_employees, depts, dept_id_map):
    """Generate employee records."""
    employees = []
    employee_details = []
    perf_reviews = []
    salary_records = []

    # Map third-level department IDs for assignment
    l3_dept_ids = [d["id"] for d in depts if d["level"] == 3]
    if not l3_dept_ids:
        l3_dept_ids = [d["id"] for d in depts if d["level"] == 2]

    used_phones = set()

    for i in range(1, num_employees + 1):
        emp_no = f"EMP{2020 + random.randint(0, 6)}{i:05d}"
        name = random_name()
        phone = random_phone()
        while phone in used_phones:
            phone = random_phone()
        used_phones.add(phone)
        email = f"{name.lower()}{random.randint(1, 999)}@ems.com".replace(" ", "")
        job_level = random_job_level()
        dept_id = random.choice(l3_dept_ids)
        city = random.choices(CITIES, weights=CITY_WEIGHTS, k=1)[0]
        status = random.choices([1, 2], weights=[0.95, 0.05], k=1)[0]

        # MySQL employee record
        employees.append({
            "employee_no": emp_no, "name": name, "phone": phone,
            "email": email, "job_level": job_level,
            "department_id": dept_id, "city": city, "status": status,
        })

        # MongoDB employee detail
        age = random.randint(22, 58)
        gender = random.choice(["男", "女"])
        marital = random.choices(
            list(MARITAL_WEIGHTS.keys()),
            weights=list(MARITAL_WEIGHTS.values()),
            k=1
        )[0]
        education = random.choices(
            list(EDUCATION_WEIGHTS.keys()),
            weights=list(EDUCATION_WEIGHTS.values()),
            k=1
        )[0]
        school = random.choice(SCHOOLS)
        major = random.choice(MAJORS)
        grad_year = 2026 - age + random.randint(21, 27)
        grad_date = f"{grad_year}-06-30"
        entry_date_str = f"{random.randint(2018, 2025)}-{random.randint(1, 12):02d}-{random.randint(1, 28):02d}"
        entry_date = datetime.strptime(entry_date_str, "%Y-%m-%d")
        salary = random_salary_range(job_level)

        # Determine initial job level based on entry date
        years_since_entry = (datetime.now() - entry_date).days / 365
        # Generate job level history
        history = []
        level_order = ["P3", "P4", "P5", "P6", "P7", "P8", "P9", "P10", "P11", "P12"]
        start_level = min(level_order.index(job_level), max(0, int(years_since_entry * 0.4)))
        current_level = level_order.index(job_level)

        for lvl_idx in range(start_level, current_level + 1):
            lvl = level_order[lvl_idx]
            eff_date = entry_date + timedelta(days=lvl_idx * 365 + random.randint(-30, 30))
            if lvl_idx == start_level:
                reason = "入职定级"
            elif lvl_idx - start_level <= 1:
                reason = "年度晋升"
            else:
                reason = random.choice(["年度晋升", "绩效晋升", "岗位晋升"])
            history.append({
                "level": lvl, "effective_date": eff_date.strftime("%Y-%m-%d"),
                "reason": reason,
            })

        employee_details.append({
            "employee_id": i, "age": age, "gender": gender,
            "marital_status": marital, "education": education,
            "school": school, "major": major,
            "graduation_date": grad_date,
            "home_address": f"{city}市{random.choice(['朝阳区','海淀区','浦东新区','南山区','西湖区'])}某某路{random.randint(1, 999)}号",
            "emergency_contact": {
                "name": random_name(),
                "relation": random.choice(["配偶", "父亲", "母亲", "兄弟", "姐妹"]),
                "phone": random_phone(),
            },
            "city": city, "entry_date": entry_date.strftime("%Y-%m-%d"),
            "job_level_history": history,
            "salary": salary,
            "create_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            "update_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        })

        # Generate performance reviews (8 quarterly + 2 yearly = 10 per employee)
        periods = []
        for year in [2024, 2025]:
            for q in ["Q1", "Q2", "Q3", "Q4"]:
                periods.append((f"{year}{q}", "QUARTERLY", f"{year}-{int(q[1])*3:02d}-01"))
            periods.append((f"{year}Y", "YEARLY", f"{year}-12-01"))

        for period, ptype, review_date_str in periods:
            score = round(random.uniform(50, 99), 1)
            # Performance grade distribution: S(5%), A(25%), B(45%), C(20%), D(5%)
            if score >= 95: grade = "S"
            elif score >= 85: grade = "A"
            elif score >= 75: grade = "B"
            elif score >= 60: grade = "C"
            else: grade = "D"

            comments = {
                "S": "表现卓越，超额完成目标",
                "A": "表现优秀，顺利完成各项任务",
                "B": "表现良好，达成预期目标",
                "C": "需要改进，部分目标未达成",
                "D": "表现不佳，需制定改进计划",
            }

            dept_name = next((d["name"] for d in depts if d["id"] == dept_id), "未知部门")
            perf_reviews.append({
                "employee_id": i, "employee_name": name,
                "department_id": dept_id, "department_name": dept_name,
                "period": period, "type": ptype,
                "score": score, "grade": grade,
                "comment": comments[grade] + f"（{period}考核）",
                "reviewer": f"{random.choice(SURNAMES)}经理",
                "review_date": review_date_str,
                "create_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "update_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            })

        # Generate salary records (2-3 per employee)
        num_records = random.randint(2, 3)
        for r in range(num_records):
            effective = entry_date + timedelta(days=r * 365 + random.randint(-15, 15))
            adj = (1 + r * random.uniform(0.05, 0.15))
            base = round(salary * adj / (1 + (num_records - 1) * 0.08), -2)
            bonus = round(base * random.uniform(0.1, 0.5), -2)
            allowance = round(random.uniform(500, 3000), -2)
            deduction = round(base * random.uniform(0.1, 0.2), -2)
            total = base + bonus + allowance - deduction

            salary_records.append({
                "employee_id": i, "employee_name": name,
                "department_id": dept_id, "department_name": next((d["name"] for d in depts if d["id"] == dept_id), "未知部门"),
                "base_salary": base, "bonus": bonus,
                "allowance": allowance, "deduction": deduction,
                "total_salary": total,
                "effective_date": effective.strftime("%Y-%m-%d"),
                "change_type": "入职定薪" if r == 0 else random.choice(["年度调整", "调薪", "晋升调薪"]),
                "change_reason": "入职初始薪资" if r == 0 else f"第{r+1}次薪资调整",
                "create_time": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            })

    return employees, employee_details, perf_reviews, salary_records


def write_departments_sql(depts, filepath):
    """Write department INSERT statements."""
    lines = [
        "-- Department seed data",
        "-- Generated by generate_data.py",
        "USE ems;",
        "",
        "INSERT INTO `department` (`id`, `name`, `code`, `parent_id`, `level`, `sort_order`, `status`) VALUES",
    ]
    values = []
    for d in depts:
        parent = "NULL" if d["parent_id"] is None else str(d["parent_id"])
        values.append(f"({d['id']}, '{d['name']}', '{d['code']}', {parent}, {d['level']}, {d['sort_order']}, 1)")
    lines.append(",\n".join(values) + ";")
    lines.append("")
    filepath.write_text("\n".join(lines), encoding="utf-8")
    print(f"  ✓ Departments SQL: {filepath} ({len(depts)} rows)")


def write_employees_sql(employees, filepath):
    """Write employee INSERT statements in batches."""
    filepath.write_text("", encoding="utf-8")
    batch_size = 500
    with filepath.open("a", encoding="utf-8") as f:
        f.write("-- Employee seed data\nUSE ems;\n\n")
        for batch_start in range(0, len(employees), batch_size):
            batch = employees[batch_start:batch_start + batch_size]
            if batch_start > 0:
                f.write(";\n\n")
            f.write("INSERT INTO `employee` (`employee_no`, `name`, `phone`, `email`, `job_level`, `department_id`, `city`, `status`) VALUES\n")
            values = []
            for e in batch:
                values.append(
                    f"('{e['employee_no']}', '{e['name']}', '{e['phone']}', "
                    f"'{e['email']}', '{e['job_level']}', {e['department_id']}, "
                    f"'{e['city']}', {e['status']})"
                )
            f.write(",\n".join(values))
        f.write(";\n")
    print(f"  ✓ Employees SQL: {filepath} ({len(employees)} rows)")


def write_mongodb_js(details, perf_reviews, salary_records, filepath):
    """Write MongoDB initialization JS script."""
    lines = [
        "// MongoDB seed data for EMS",
        "// Generated by generate_data.py",
        "",
        "db = db.getSiblingDB('ems');",
        "",
        "print('Inserting employee details...');",
        "const details = " + json.dumps(details, ensure_ascii=False) + ";",
        "if (details.length > 0) {",
        "  db.employee_detail.insertMany(details, { ordered: false });",
        "}",
        "",
        "print('Inserting performance reviews...');",
    ]

    # Split perf reviews into batches (too large for single insert)
    batch_size = 5000
    for i in range(0, len(perf_reviews), batch_size):
        batch = perf_reviews[i:i + batch_size]
        lines.append(f"db.performance_review.insertMany({json.dumps(batch, ensure_ascii=False)}, {{ ordered: false }});")

    lines.append("")
    lines.append("print('Inserting salary records...');")
    for i in range(0, len(salary_records), batch_size):
        batch = salary_records[i:i + batch_size]
        lines.append(f"db.salary_record.insertMany({json.dumps(batch, ensure_ascii=False)}, {{ ordered: false }});")

    lines.append("")
    lines.append("print('Seed data insertion complete.');")
    lines.append(f"print('  Details: ' + db.employee_detail.countDocuments() + ' documents');")
    lines.append(f"print('  Performance: ' + db.performance_review.countDocuments() + ' documents');")
    lines.append(f"print('  Salary: ' + db.salary_record.countDocuments() + ' documents');")

    filepath.write_text("\n".join(lines), encoding="utf-8")
    print(f"  ✓ MongoDB seed JS: {filepath}")
    print(f"    Details: {len(details)}, Performance: {len(perf_reviews)}, Salary: {len(salary_records)}")


def main():
    print("=" * 50)
    print("EMS Seed Data Generator")
    print("=" * 50)
    print(f"Target: {TOTAL_EMPLOYEES} employees")
    print()

    # Seed random for reproducibility
    random.seed(42)

    # Generate departments
    print("[1/4] Generating departments...")
    depts, dept_id_map = generate_departments()
    print(f"  {len(depts)} departments ({sum(1 for d in depts if d['level']==1)} L1, {sum(1 for d in depts if d['level']==2)} L2, {sum(1 for d in depts if d['level']==3)} L3)")

    # Generate employees and related data
    print(f"[2/4] Generating {TOTAL_EMPLOYEES} employees with performance & salary data...")
    employees, details, perf_reviews, salary_records = generate_employees(TOTAL_EMPLOYEES, depts, dept_id_map)
    print(f"  Employees: {len(employees)}, Details: {len(details)}")
    print(f"  Performance reviews: {len(perf_reviews)}, Salary records: {len(salary_records)}")

    # Write SQL files
    print("[3/4] Writing SQL files...")
    out_dir = OUTPUT_DIR
    write_departments_sql(depts, out_dir / "departments.sql")
    write_employees_sql(employees, out_dir / "employees.sql")

    # Write MongoDB JS
    print("[4/4] Writing MongoDB seed script...")
    write_mongodb_js(details, perf_reviews, salary_records, out_dir / "mongodb_seed.js")

    print()
    print("=" * 50)
    print("Seed data generation complete!")
    print("=" * 50)
    print()
    print("Output files:")
    print(f"  {out_dir / 'departments.sql'}")
    print(f"  {out_dir / 'employees.sql'}")
    print(f"  {out_dir / 'mongodb_seed.js'}")
    print()
    print("To load data:")
    print("  MySQL: docker exec -i ems-mysql mysql -uems -pems123 ems < scripts/departments.sql")
    print("  MySQL: docker exec -i ems-mysql mysql -uems -pems123 ems < scripts/employees.sql")
    print("  MongoDB: docker exec -i ems-mongodb mongosh -u ems -p ems123 ems < scripts/mongodb_seed.js")


if __name__ == "__main__":
    main()
