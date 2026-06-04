// ============================================
// EMS MongoDB Initialization Script
// MongoDB 6.0
// ============================================

// Switch to EMS database
db = db.getSiblingDB('ems');

// Create user if running in a non-auth context (for seed initialization)
// In docker-compose, user is created via environment variables

// ============================================
// Collection: employee_detail
// ============================================
db.createCollection('employee_detail', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['employee_id', 'age', 'city'],
            properties: {
                employee_id: {
                    bsonType: 'long',
                    description: 'FK to MySQL employee.id'
                },
                age: {
                    bsonType: 'int',
                    minimum: 18,
                    maximum: 70
                },
                gender: {
                    bsonType: 'string',
                    enum: ['男', '女']
                },
                marital_status: {
                    bsonType: 'string',
                    enum: ['未婚', '已婚', '离异', '丧偶']
                },
                education: {
                    bsonType: 'string',
                    enum: ['高中', '大专', '本科', '硕士', '博士']
                },
                school: { bsonType: 'string' },
                major: { bsonType: 'string' },
                graduation_date: { bsonType: 'date' },
                home_address: { bsonType: 'string' },
                emergency_contact: {
                    bsonType: 'object',
                    properties: {
                        name: { bsonType: 'string' },
                        relation: { bsonType: 'string' },
                        phone: { bsonType: 'string' }
                    }
                },
                city: { bsonType: 'string' },
                entry_date: { bsonType: 'date' },
                job_level_history: {
                    bsonType: 'array',
                    items: {
                        bsonType: 'object',
                        properties: {
                            level: { bsonType: 'string' },
                            effective_date: { bsonType: 'date' },
                            reason: { bsonType: 'string' }
                        }
                    }
                },
                salary: { bsonType: 'double' },
                create_time: { bsonType: 'date' },
                update_time: { bsonType: 'date' }
            }
        }
    }
});

// Indexes for employee_detail
db.employee_detail.createIndex({ employee_id: 1 }, { unique: true, name: 'idx_employee_id' });
db.employee_detail.createIndex({ city: 1 }, { name: 'idx_city' });
db.employee_detail.createIndex({ age: 1 }, { name: 'idx_age' });
db.employee_detail.createIndex({ salary: 1 }, { name: 'idx_salary' });
db.employee_detail.createIndex({ 'job_level_history.level': 1 }, { name: 'idx_job_level' });

// ============================================
// Collection: performance_review
// ============================================
db.createCollection('performance_review', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['employee_id', 'period', 'type', 'score', 'grade'],
            properties: {
                employee_id: { bsonType: 'long' },
                employee_name: { bsonType: 'string' },
                department_id: { bsonType: 'long' },
                department_name: { bsonType: 'string' },
                period: { bsonType: 'string' },
                type: {
                    bsonType: 'string',
                    enum: ['QUARTERLY', 'YEARLY']
                },
                score: {
                    bsonType: 'double',
                    minimum: 0,
                    maximum: 100
                },
                grade: {
                    bsonType: 'string',
                    enum: ['S', 'A', 'B', 'C', 'D']
                },
                comment: { bsonType: 'string' },
                reviewer: { bsonType: 'string' },
                review_date: { bsonType: 'date' },
                create_time: { bsonType: 'date' },
                update_time: { bsonType: 'date' }
            }
        }
    }
});

// Indexes for performance_review
db.performance_review.createIndex({ employee_id: 1, period: 1 }, { unique: true, name: 'idx_employee_period' });
db.performance_review.createIndex({ department_id: 1 }, { name: 'idx_department' });
db.performance_review.createIndex({ grade: 1 }, { name: 'idx_grade' });
db.performance_review.createIndex({ period: 1 }, { name: 'idx_period' });
db.performance_review.createIndex({ type: 1 }, { name: 'idx_type' });

// ============================================
// Collection: salary_record
// ============================================
db.createCollection('salary_record', {
    validator: {
        $jsonSchema: {
            bsonType: 'object',
            required: ['employee_id', 'base_salary', 'total_salary', 'effective_date'],
            properties: {
                employee_id: { bsonType: 'long' },
                employee_name: { bsonType: 'string' },
                department_id: { bsonType: 'long' },
                department_name: { bsonType: 'string' },
                base_salary: { bsonType: 'double' },
                bonus: { bsonType: 'double' },
                allowance: { bsonType: 'double' },
                deduction: { bsonType: 'double' },
                total_salary: { bsonType: 'double' },
                effective_date: { bsonType: 'date' },
                change_type: { bsonType: 'string' },
                change_reason: { bsonType: 'string' },
                create_time: { bsonType: 'date' }
            }
        }
    }
});

// Indexes for salary_record
db.salary_record.createIndex({ employee_id: 1, effective_date: -1 }, { name: 'idx_employee_date' });
db.salary_record.createIndex({ department_id: 1 }, { name: 'idx_department' });
db.salary_record.createIndex({ effective_date: -1 }, { name: 'idx_date' });

print('EMS MongoDB initialization completed successfully.');
